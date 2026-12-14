package com.aqu.coding.auth.cp;

import com.aqu.coding.auth.learning.LearningService;
import com.aqu.coding.auth.learning.Submission;
import com.aqu.coding.auth.learning.Verdict;
import com.aqu.coding.auth.model.UserAccount;
import com.aqu.coding.auth.service.AuthService;
import java.util.*;

/** Session-verified orchestration of CP roadmap progress, internal judge sync, and recommendations. */
public final class CpLearningService {
    private final AuthService auth;
    private final LearningService learning;
    private final CpCatalog catalog;
    private final CpProgressStore store;

    public CpLearningService(AuthService auth, LearningService learning, CpCatalog catalog, CpProgressStore store) {
        this.auth = Objects.requireNonNull(auth);
        this.learning = Objects.requireNonNull(learning);
        this.catalog = Objects.requireNonNull(catalog);
        this.store = Objects.requireNonNull(store);
    }

    private UserAccount user() { return auth.requireUser(); }

    public List<CpTopic> allTopics() { return catalog.topics(); }

    public List<CpTopic> topicsForLevel(CpLevel level) {
        return catalog.topics().stream().filter(t -> t.level() == level).toList();
    }

    public Optional<CpTopic> findTopic(String id) { return catalog.find(id); }

    public List<CpTopic> prerequisiteTopics(CpTopic topic) {
        List<CpTopic> list = new ArrayList<>();
        for (String preId : topic.prerequisites()) {
            catalog.find(preId).ifPresent(list::add);
        }
        return list;
    }

    public List<CpTopic> unlockedNext(String topicId) {
        List<CpTopic> list = new ArrayList<>();
        for (CpTopic t : catalog.topics()) {
            if (t.prerequisites().contains(topicId)) list.add(t);
        }
        return list;
    }

    public Map<String, CpTopicProgress> progressMap() {
        UserAccount u = user();
        return store.load(u.universityId());
    }

    public CpTopicProgress progressFor(String topicId) {
        return progressMap().getOrDefault(topicId, CpTopicProgress.empty());
    }

    public boolean arePrerequisitesMet(CpTopic topic, Map<String, CpTopicProgress> progress) {
        for (String preId : topic.prerequisites()) {
            CpTopicProgress p = progress.getOrDefault(preId, CpTopicProgress.empty());
            if (!p.status().isDone()) return false;
        }
        return true;
    }

    /** Combines checked external problems with built-in AQU Coding problems solved via the judge. */
    public Set<String> effectiveSolvedProblems(CpTopic topic, CpTopicProgress progress, Set<String> platformSolvedIds) {
        Set<String> solved = new LinkedHashSet<>(progress.completedProblems());
        for (CpPracticeProblem prob : topic.problems()) {
            if (prob.hasInternalProblem() && platformSolvedIds.contains(prob.internalProblemId())) {
                solved.add(prob.id());
            }
        }
        return Collections.unmodifiableSet(solved);
    }

    public synchronized void setTopicStatus(String topicId, TopicStatus status) {
        UserAccount u = user();
        catalog.find(topicId).orElseThrow(() -> new IllegalArgumentException("Unknown topic: " + topicId));
        Map<String, CpTopicProgress> current = new LinkedHashMap<>(store.load(u.universityId()));
        CpTopicProgress prev = current.getOrDefault(topicId, CpTopicProgress.empty());
        current.put(topicId, prev.withStatus(status));
        store.save(u.universityId(), current);
    }

    public synchronized void toggleResource(String topicId, String resourceId) {
        UserAccount u = user();
        CpTopic topic = catalog.find(topicId).orElseThrow(() -> new IllegalArgumentException("Unknown topic: " + topicId));
        if (topic.resources().stream().noneMatch(r -> r.id().equals(resourceId))) {
            throw new IllegalArgumentException("Unknown resource: " + resourceId);
        }
        Map<String, CpTopicProgress> current = new LinkedHashMap<>(store.load(u.universityId()));
        CpTopicProgress prev = current.getOrDefault(topicId, CpTopicProgress.empty());
        current.put(topicId, prev.toggleResource(resourceId));
        store.save(u.universityId(), current);
    }

    public synchronized void toggleProblem(String topicId, String problemId) {
        UserAccount u = user();
        CpTopic topic = catalog.find(topicId).orElseThrow(() -> new IllegalArgumentException("Unknown topic: " + topicId));
        if (topic.problems().stream().noneMatch(p -> p.id().equals(problemId))) {
            throw new IllegalArgumentException("Unknown problem: " + problemId);
        }
        Map<String, CpTopicProgress> current = new LinkedHashMap<>(store.load(u.universityId()));
        CpTopicProgress prev = current.getOrDefault(topicId, CpTopicProgress.empty());
        current.put(topicId, prev.toggleProblem(problemId));
        store.save(u.universityId(), current);
    }

    /** Recommends the next topic considering prerequisites, weak areas, solved problems, level, and branches. */
    public CpRecommendation.Plan recommendNext() {
        UserAccount u = user();
        Map<String, CpTopicProgress> progress = store.load(u.universityId());
        Set<String> platformSolved = learning.solvedProblemIds();

        // Detect weak areas: internal problems with failed submissions and no accepted solution yet
        Set<String> weakInternalProblems = new HashSet<>();
        for (Submission s : learning.mySubmissions()) {
            if (s.result().verdict() != Verdict.ACCEPTED && !platformSolved.contains(s.problemId())) {
                weakInternalProblems.add(s.problemId());
            }
        }

        int completedTopics = 0;
        Set<String> totalDistinctSolved = new LinkedHashSet<>();
        List<CpRecommendation.Candidate> candidates = new ArrayList<>();

        for (CpTopic topic : catalog.topics()) {
            CpTopicProgress tp = progress.getOrDefault(topic.id(), CpTopicProgress.empty());
            Set<String> solved = effectiveSolvedProblems(topic, tp, platformSolved);
            totalDistinctSolved.addAll(solved);

            if (tp.status().isDone()) {
                completedTopics++;
                continue;
            }

            int totalPre = topic.prerequisites().size();
            int metPre = 0;
            List<String> missingPreNames = new ArrayList<>();
            for (String preId : topic.prerequisites()) {
                if (progress.getOrDefault(preId, CpTopicProgress.empty()).status().isDone()) {
                    metPre++;
                } else {
                    catalog.find(preId).ifPresent(p -> missingPreNames.add(p.name()));
                }
            }
            boolean unlocked = metPre == totalPre;

            boolean hasFailedInternal = topic.problems().stream()
                    .anyMatch(p -> p.hasInternalProblem() && weakInternalProblems.contains(p.internalProblemId()));
            boolean stalledInProgress = (tp.status() == TopicStatus.LEARNING || tp.status() == TopicStatus.PRACTICING)
                    && solved.size() < Math.max(1, topic.suggestedProblemCount() / 2);
            boolean weakArea = hasFailedInternal || stalledInProgress;

            int downstreamCount = unlockedNext(topic.id()).size();
            int score = 0;
            if (unlocked) {
                score += 1000;
            } else {
                double ratio = totalPre == 0 ? 1.0 : (double) metPre / totalPre;
                score += (int) Math.round(ratio * 220) - 650;
            }

            if (tp.status() == TopicStatus.PRACTICING) score += 260;
            else if (tp.status() == TopicStatus.LEARNING) score += 220;

            if (hasFailedInternal) score += 310;
            else if (stalledInProgress) score += 110;

            score -= topic.level().order() * 145;
            score += Math.min(4, downstreamCount) * 35;
            score += Math.min(topic.suggestedProblemCount(), solved.size()) * 18;

            List<String> tags = new ArrayList<>();
            if (unlocked) tags.add(totalPre == 0 ? "Foundation entry" : "Prerequisites met");
            else tags.add("Needs: " + String.join(", ", missingPreNames));
            if (tp.status() == TopicStatus.LEARNING || tp.status() == TopicStatus.PRACTICING) {
                tags.add("In progress (" + tp.status().displayName() + ")");
            }
            if (hasFailedInternal) tags.add("Weak area from judge attempts");
            if (downstreamCount > 0) tags.add("Unlocks " + downstreamCount + " topic" + (downstreamCount > 1 ? "s" : ""));
            tags.add(topic.level().shortTitle());

            String reason;
            if (hasFailedInternal) {
                reason = "You have unsolved attempts in linked judge challenges—strengthening this topic will resolve a weak area.";
            } else if (tp.status() == TopicStatus.LEARNING || tp.status() == TopicStatus.PRACTICING) {
                reason = "You already started this module (" + solved.size() + "/" + topic.suggestedProblemCount()
                        + " target problems solved). Finishing it unlocks " + downstreamCount + " next module" + (downstreamCount == 1 ? "" : "s") + ".";
            } else if (unlocked) {
                reason = totalPre == 0
                        ? "Recommended starting point for " + topic.level().title() + "."
                        : "All prerequisites are complete and this builds directly into " + downstreamCount + " downstream topic" + (downstreamCount == 1 ? "" : "s") + ".";
            } else {
                reason = "Complete prerequisite" + (missingPreNames.size() > 1 ? "s" : "") + " (" + String.join(", ", missingPreNames) + ") first.";
            }

            candidates.add(new CpRecommendation.Candidate(topic, score, reason, tags, weakArea));
        }

        candidates.sort(Comparator.comparingInt(CpRecommendation.Candidate::score).reversed()
                .thenComparingInt(c -> c.topic().level().order())
                .thenComparing(c -> c.topic().code()));

        CpRecommendation.Candidate top = candidates.isEmpty() ? null : candidates.get(0);
        List<CpRecommendation.Candidate> alts = candidates.size() <= 1
                ? List.of()
                : candidates.subList(1, Math.min(4, candidates.size()));

        return new CpRecommendation.Plan(top, alts, completedTopics, catalog.topics().size(), totalDistinctSolved.size());
    }
}
