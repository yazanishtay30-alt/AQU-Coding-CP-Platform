package com.aqu.coding.auth.learning;

import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/** Validates all learning operations against the LIVE authenticated session and role. */
public final class LearningService {
    private final AuthService auth;
    private final LearningRepository repository;
    private final JudgeRunner judge;
    public LearningService(AuthService auth,LearningRepository repository,JudgeRunner judge){
        this.auth=Objects.requireNonNull(auth);this.repository=Objects.requireNonNull(repository);this.judge=Objects.requireNonNull(judge);
    }
    private UserAccount user(){return auth.requireUser();}
    private UserAccount editor(){
        UserAccount a=user();
        if(a.role()!=Role.COACH&&a.role()!=Role.ADMINISTRATOR)throw new AuthException("Coach or Administrator access required.");
        return a;
    }
    private void canEdit(UserAccount who,CodingProblem p){
        if(who.role()!=Role.ADMINISTRATOR && !p.authorId().equals(who.universityId()))
            throw new AuthException("You can only edit problems that you authored.");
    }
    public List<CodingProblem> catalog(){
        user();return repository.problems().stream().filter(CodingProblem::published).toList();
    }
    public CodingProblem findVisible(String id) {
        UserAccount who=user();
        CodingProblem p=repository.problem(id).orElseThrow(()->new IllegalArgumentException("Problem not found."));
        if(!p.published() && who.role()!=Role.ADMINISTRATOR && !p.authorId().equals(who.universityId()))
            throw new AuthException("This problem is not published.");
        return p;
    }
    public List<CodingProblem> editableProblems(){
        UserAccount who=editor();
        if(who.role()==Role.ADMINISTRATOR)return repository.problems();
        return repository.problems().stream().filter(p->p.authorId().equals(who.universityId())).toList();
    }
    public CodingProblem create(String title,String topic,Difficulty difficulty,String description,
                                String starterCode,List<TestCase> cases) {
        UserAccount who=editor();
        CodingProblem p=new CodingProblem(UUID.randomUUID().toString(),title.trim(),topic.trim(),difficulty,
                description.trim(),starterCode,cases,who.universityId(),true,Instant.now());
        repository.create(p);return p;
    }
    public void edit(String id,String title,String topic,Difficulty difficulty,String description,
                     String starterCode,List<TestCase> cases) {
        UserAccount who=editor();
        CodingProblem old=repository.problem(id).orElseThrow(()->new IllegalArgumentException("Problem not found."));
        canEdit(who,old);
        repository.update(old.withContent(title.trim(),topic.trim(),difficulty,description.trim(),starterCode,cases));
    }
    public void setPublished(String id,boolean state){
        UserAccount who=editor();
        CodingProblem p=repository.problem(id).orElseThrow(()->new IllegalArgumentException("Problem not found."));
        canEdit(who,p);repository.update(p.withPublished(state));
    }
    public JudgeResult runSamples(String problemId,String source) {
        return runSamples(problemId, source, ProgrammingLanguage.JAVA);
    }
    public JudgeResult runSamples(String problemId,String source, ProgrammingLanguage language) {
        Session starting=auth.activeSession();
        CodingProblem p=findVisible(problemId);
        JudgeResult result=judge.judge(language,source,p.samples());
        if(!auth.isActive(starting))throw new AuthException("Session ended while running. Sign in again.");
        return result;
    }
    public Submission submit(String problemId,String source) {
        return submit(problemId, source, ProgrammingLanguage.JAVA);
    }
    public Submission submit(String problemId,String source, ProgrammingLanguage language) {
        UserAccount a=user();
        if(a.role()!=Role.USER)throw new AuthException("Submissions are for Student / User accounts. Coaches may use Run Samples.");
        Session starting=auth.activeSession();
        CodingProblem p=findVisible(problemId);
        JudgeResult result=judge.judge(language,source,p.tests());
        // Save only if the SAME student session is still active and the problem remains published.
        synchronized (auth) {
            if(!auth.isActive(starting)||!auth.requireUser().universityId().equals(a.universityId()))
                throw new AuthException("Signed out during judging; result was not saved.");
            CodingProblem latest=findVisible(problemId);
            if(!latest.published())throw new AuthException("The problem was archived during judging. Result not saved.");
            Submission s=new Submission(UUID.randomUUID().toString(),a.universityId(),p.id(),source,result,Instant.now(),language);
            repository.addSubmission(s);
            return s;
        }
    }
    public List<Submission> mySubmissions(){
        String id=user().universityId();
        return repository.submissions().stream().filter(s->s.studentId().equals(id))
                .sorted(Comparator.comparing(Submission::createdAt).reversed()).toList();
    }
    public List<Submission> reviewSubmissions(){
        UserAccount reviewer=editor();
        if(reviewer.role()==Role.ADMINISTRATOR)return repository.submissions().stream()
                .sorted(Comparator.comparing(Submission::createdAt).reversed()).toList();
        Set<String> owned=repository.problems().stream().filter(p->p.authorId().equals(reviewer.universityId()))
                .map(CodingProblem::id).collect(Collectors.toSet());
        return repository.submissions().stream().filter(s->owned.contains(s.problemId()))
                .sorted(Comparator.comparing(Submission::createdAt).reversed()).toList();
    }
    public ProgressSummary myProgress(){
        UserAccount a = user();
        return progressFor(a.universityId(),repository.submissions(),a.fullName());
    }
    public List<ProgressSummary> leaderboard(){
        user();
        Map<String,List<Submission>> grouped=repository.submissions().stream().collect(Collectors.groupingBy(Submission::studentId));
        Map<String,String> names = auth.leaderboardNames(grouped.keySet());
        return grouped.entrySet().stream().map(e->progressFor(e.getKey(),e.getValue(),names.getOrDefault(e.getKey(),"Unknown student")))
                .sorted(Comparator.comparingInt(ProgressSummary::xp).reversed()
                        .thenComparing(ProgressSummary::studentName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(ProgressSummary::studentId))
                .limit(100).toList();
    }
    private ProgressSummary progressFor(String id,List<Submission> subs,String name){
        Map<String,Submission> best=new HashMap<>();int attemptCount=0;
        for(Submission sub:subs){
            if(!id.equals(sub.studentId()))continue;
            attemptCount++;
            if(sub.result().verdict()==Verdict.ACCEPTED)best.putIfAbsent(sub.problemId(),sub);
        }
        int xp=0;
        for(String pid:best.keySet()){
            CodingProblem p=repository.problem(pid).orElse(null);
            if(p!=null)xp+=p.difficulty().points();
        }
        return new ProgressSummary(id,best.size(),attemptCount,xp,name);
    }
    public Set<String> solvedProblemIds(){
        return mySubmissions().stream().filter(s->s.result().verdict()==Verdict.ACCEPTED)
                .map(Submission::problemId).collect(Collectors.toUnmodifiableSet());
    }
    public Optional<Submission> submissionDetails(String id){
        UserAccount a=user();
        return repository.submissions().stream().filter(s->s.id().equals(id))
                .filter(s->s.studentId().equals(a.universityId()) ||
                        a.role()==Role.ADMINISTRATOR ||
                        (a.role()==Role.COACH && repository.problem(s.problemId())
                                .map(p->p.authorId().equals(a.universityId())).orElse(false)))
                .findFirst();
    }
}
