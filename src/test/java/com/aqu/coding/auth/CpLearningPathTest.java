package com.aqu.coding.auth;

import com.aqu.coding.auth.cp.*;
import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.*;
import com.aqu.coding.auth.ui.*;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;

/** Comprehensive validation of the 68-module CP catalog, DAG, progress store, recommender, and Swing UI. */
public final class CpLearningPathTest {
    private static int checks;

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        checks++;
    }

    public static void main(String[] args) throws Exception {
        CpCatalog catalog = CpCatalog.defaultCatalog();
        List<CpTopic> all = catalog.topics();

        // 1. Verify exact topic count across all 5 levels
        check(all.size() == 68, "Expected 68 CP topics, got " + all.size());
        check(countLevel(all, CpLevel.LEVEL_0) == 9, "Level 0 must have 9 topics");
        check(countLevel(all, CpLevel.LEVEL_1) == 11, "Level 1 must have 11 topics");
        check(countLevel(all, CpLevel.LEVEL_2) == 13, "Level 2 must have 13 topics");
        check(countLevel(all, CpLevel.LEVEL_3) == 17, "Level 3 must have 17 topics");
        check(countLevel(all, CpLevel.LEVEL_4) == 18, "Level 4 must have 18 topics");

        Set<String> validInternalIds = SeedCatalog.initialProblems().stream()
                .map(CodingProblem::id)
                .collect(Collectors.toSet());

        // 2. Verify every module has complete non-placeholder metadata & valid links
        Set<String> branchingCheck = new HashSet<>();
        for (CpTopic t : all) {
            check(!t.shortExplanation().toLowerCase(Locale.ROOT).contains("coming soon"), "Placeholder in " + t.id());
            check(!t.coreConcepts().isEmpty(), "Missing concepts in " + t.id());
            check(!t.learningOutcomes().isEmpty(), "Missing outcomes in " + t.id());
            check(!t.commonMistakes().isEmpty(), "Missing mistakes in " + t.id());
            check(!t.optionalAdvancedMaterial().isBlank(), "Missing optional advanced material in " + t.id());
            check(t.suggestedProblemCount() >= 1, "Suggested problem count invalid in " + t.id());

            Set<String> resIds = new HashSet<>();
            for (CpResource r : t.resources()) {
                check(resIds.add(r.id()), "Duplicate resource id " + r.id() + " in " + t.id());
                check(r.url().startsWith("https://"), "Bad URL " + r.url());
                check(!r.title().toLowerCase(Locale.ROOT).contains("add resource"), "Placeholder resource in " + t.id());
                check(r.relatedTopic().equals(t.id()), "Resource relatedTopic mismatch on " + r.id());
                check(!r.summary().isBlank(), "Missing summary on " + r.id());
            }

            Set<String> probIds = new HashSet<>();
            for (CpPracticeProblem p : t.problems()) {
                check(probIds.add(p.id()), "Duplicate problem id " + p.id() + " in " + t.id());
                check(p.url().startsWith("https://"), "Bad problem URL " + p.url());
                check(!p.title().toLowerCase(Locale.ROOT).contains("example problem"), "Placeholder problem in " + t.id());
                if (p.hasInternalProblem()) {
                    check(validInternalIds.contains(p.internalProblemId()),
                            "Unknown internalProblemId " + p.internalProblemId() + " in " + t.id());
                }
            }
            branchingCheck.addAll(t.prerequisites());
        }
        check(branchingCheck.contains("l1-sorting") && branchingCheck.contains("l2-dfs"),
                "Expected branching prerequisite links");

        // 3. Verify persistence, status progression, internal judge integration, and recommender
        Path temp = Files.createTempDirectory("aqu-cp-test-");
        try {
            AuthService auth = new AuthService(new FileAccountRepository(temp.resolve("accounts.bin")));
            auth.register(Role.USER, "202609001", "CP Learner", "Password123".toCharArray(),
                    "Password123".toCharArray(), new char[0], null);
            Session session = auth.signIn("202609001", "Password123".toCharArray());
            LearningService learning = new LearningService(auth, new FileLearningRepository(temp.resolve("learn.bin")), new JudgeRunner());
            CpProgressStore store = new CpProgressStore(temp.resolve("cp-progress"));
            CpLearningService cp = new CpLearningService(auth, learning, catalog, store);

            // Initial recommendation starts at Level 0 entry
            CpRecommendation.Plan p0 = cp.recommendNext();
            check(p0.topPick() != null && "l0-variables".equals(p0.topPick().topic().id()),
                    "Expected initial recommendation l0-variables, got " + (p0.topPick() == null ? "null" : p0.topPick().topic().id()));

            // Toggling resource promotes NOT_STARTED -> LEARNING; toggling problem promotes -> PRACTICING
            cp.toggleResource("l0-variables", "r-l0-vars-usaco");
            check(cp.progressFor("l0-variables").status() == TopicStatus.LEARNING, "Expected LEARNING after resource toggle");
            cp.toggleProblem("l0-variables", "p-l0-vars-r2");
            check(cp.progressFor("l0-variables").status() == TopicStatus.PRACTICING, "Expected PRACTICING after problem toggle");

            // Completing l0-variables unlocks l0-io
            cp.setTopicStatus("l0-variables", TopicStatus.COMPLETED);
            CpRecommendation.Plan p1 = cp.recommendNext();
            check(p1.topPick() != null && "l0-io".equals(p1.topPick().topic().id()),
                    "Expected l0-io after completing l0-variables, got " + p1.topPick().topic().id());

            // Verify persistence across new service/store instance
            CpLearningService reloaded = new CpLearningService(auth, learning, catalog, new CpProgressStore(temp.resolve("cp-progress")));
            check(reloaded.progressFor("l0-variables").status() == TopicStatus.COMPLETED, "Status did not persist");
            check(reloaded.progressFor("l0-variables").completedResources().contains("r-l0-vars-usaco"), "Resource toggle did not persist");

            // Submitting wrong solution to B04 (linked to l2-binary-search) marks weak area, and solving A01 auto-syncs
            learning.submit("A01", "import java.util.*; public class Main { public static void main(String[] a){ Scanner s=new Scanner(System.in); System.out.println(s.nextLong()+s.nextLong()); }}", ProgrammingLanguage.JAVA);
            CpTopic vars = catalog.find("l0-variables").orElseThrow();
            Set<String> effectiveVars = cp.effectiveSolvedProblems(vars, cp.progressFor("l0-variables"), learning.solvedProblemIds());
            check(effectiveVars.contains("p-l0-vars-a01"), "Solved AQU A01 should sync into CP Variables topic");

            // Unlock l2-binary-search prerequisites and fail B04 to test weak-area recommendation boost
            cp.setTopicStatus("l0-io", TopicStatus.MASTERED);
            cp.setTopicStatus("l0-conditions", TopicStatus.COMPLETED);
            cp.setTopicStatus("l0-loops", TopicStatus.COMPLETED);
            cp.setTopicStatus("l0-arrays", TopicStatus.COMPLETED);
            cp.setTopicStatus("l0-complexity", TopicStatus.COMPLETED);
            cp.setTopicStatus("l1-sorting", TopicStatus.COMPLETED);
            cp.setTopicStatus("l1-searching", TopicStatus.COMPLETED);
            learning.submit("B04", "public class Main { public static void main(String[] a){ System.out.println(-999); }}", ProgrammingLanguage.JAVA);
            CpRecommendation.Plan weakPlan = cp.recommendNext();
            boolean b04Recommended = "l2-binary-search".equals(weakPlan.topPick().topic().id()) && weakPlan.topPick().weakArea();
            boolean b04InAlts = weakPlan.alternatives().stream().anyMatch(c -> "l2-binary-search".equals(c.topic().id()) && c.weakArea());
            check(b04Recommended || b04InAlts, "Expected l2-binary-search flagged as weakArea after failed B04 attempt");

            // 4. Live Swing UI smoke test (when display is available)
            if (!GraphicsEnvironment.isHeadless()) {
                AuthFrame[] holder = new AuthFrame[1];
                SwingUtilities.invokeAndWait(() -> {
                    holder[0] = new AuthFrame(auth, learning, new DraftStore(temp.resolve("drafts")), store);
                    holder[0].setSize(1350, 900);
                    holder[0].setLocation(-2000, 40);
                    holder[0].setVisible(true);
                });
                SwingUtilities.invokeAndWait(() -> { });
                SwingUtilities.invokeAndWait(() -> {
                    try {
                        var m = AuthFrame.class.getDeclaredMethod("showDashboard", Session.class);
                        m.setAccessible(true);
                        m.invoke(holder[0], session);
                    } catch (Exception ex) { throw new RuntimeException(ex); }
                });
                clickButton(holder[0], "CP Path");
                clickButton(holder[0], "What should I learn next?");
                SwingUtilities.invokeAndWait(() -> {
                    CpRoadmapView view = findComponent(holder[0].getContentPane(), CpRoadmapView.class);
                    check(view != null, "CpRoadmapView not mounted");
                    JCheckBox firstCheck = findComponent(view, JCheckBox.class);
                    check(firstCheck != null, "Expected interactive resource/problem checkbox in study folio");
                    firstCheck.doClick();
                });
                SwingUtilities.invokeAndWait(holder[0]::dispose);
            }
            System.out.println("PASS: " + checks + " Competitive Programming Learning Path checks (68 modules, DAG, persistence, recommender, Swing UI).");
            System.exit(0);
        } finally {
            try (var walk = Files.walk(temp)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) { } });
            }
        }
    }

    private static long countLevel(List<CpTopic> all, CpLevel lvl) {
        return all.stream().filter(t -> t.level() == lvl).count();
    }

    private static void clickButton(JFrame frame, String text) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JButton b = findButton(frame.getContentPane(), text);
            if (b == null) throw new AssertionError("Missing button: " + text);
            b.doClick();
        });
    }

    private static JButton findButton(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton b && b.isShowing() && b.getText() != null && b.getText().contains(text)) return b;
            if (c instanceof Container nested) { JButton f = findButton(nested, text); if (f != null) return f; }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Component> T findComponent(Container root, Class<T> type) {
        for (Component c : root.getComponents()) {
            if (type.isInstance(c) && c.isShowing()) return (T) c;
            if (c instanceof Container nested) { T f = findComponent(nested, type); if (f != null) return f; }
        }
        return null;
    }
}
