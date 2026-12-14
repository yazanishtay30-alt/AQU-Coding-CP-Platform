package com.aqu.coding.auth;

import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.Role;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.FileAccountRepository;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

/** Regression tests for constraints, legacy storage and name-based leaderboard ordering. */
public final class TargetedFixTest {
    private static int checks;
    private static void check(boolean valid, String label) {
        if (!valid) throw new AssertionError(label);
        checks++;
    }
    private static void reject(Runnable action, String label) {
        try { action.run(); throw new AssertionError("Accepted: " + label); }
        catch (IllegalArgumentException | AuthException expected) { checks++; }
    }
    private static final char[] PASSWORD = "Password123".toCharArray();
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final List<TestCase> TESTS = List.of(new TestCase("1", "1", true), new TestCase("2", "2", false));

    private static void register(AuthService auth, String id, String name) {
        auth.register(Role.USER,id,name,PASSWORD,PASSWORD,new char[0],null);
    }
    private static Submission accepted(String id, String user, String problem) {
        return new Submission(id,user,problem,"solution",new JudgeResult(Verdict.ACCEPTED,2,2,5,"OK"),NOW);
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("aqu-three-fixes-");
        try {
            List<CodingProblem> seeds = SeedCatalog.initialProblems();
            check(seeds.size()==36,"36 built-ins");
            for (CodingProblem p : seeds) {
                check(!p.constraints().isBlank(),"Missing constraints: " + p.id());
                check(!p.statement().contains("\n\nConstraints:\n"),"Statement has duplicated constraints: " + p.id());
                check(p.withPublished(false).constraints().equals(p.constraints()),"Archive preserves constraints: " + p.id());
            }
            check(seeds.stream().mapToInt(p->p.tests().size()).sum()==161,"All 161 existing tests remain");
            reject(()->CodingProblem.describe("Statement","   "),"blank author constraints");
            reject(()->CodingProblem.describe(" ","1 <= N <= 2"),"blank statement");
            Path file = dir.resolve("learning.bin");
            FileLearningRepository repo = new FileLearningRepository(file);
            // Recreate the old V2 representation using the unchanged binary writer.
            for (CodingProblem p : seeds) {
                repo.update(p.withContent(p.title(),p.topic(),p.difficulty(),p.statement(),p.starterCode(),p.tests()));
            }
            CodingProblem archived=repo.problem("A01").orElseThrow().withPublished(false);
            repo.update(archived);
            CodingProblem edited=repo.problem("A02").orElseThrow();
            repo.update(edited.withContent(edited.title(),edited.topic(),edited.difficulty(),"Custom rewritten statement",edited.starterCode(),edited.tests()));
            CodingProblem oldCustom=new CodingProblem("legacy-custom","Existing custom","Basics",Difficulty.EASY,"Original custom statement","",TESTS,"202600005",true,NOW);
            repo.create(oldCustom);
            CodingProblem newCustom=new CodingProblem("new-custom","New custom","Basics",Difficulty.EASY,CodingProblem.describe("Read X. Print X.","1 <= X <= 2."),"",TESTS,"202600005",true,NOW);
            repo.create(newCustom);
            repo.addSubmission(accepted("first","202600001","A01"));
            byte[] oldBytes=Files.readAllBytes(file);
            repo=new FileLearningRepository(file);
            check(Arrays.equals(oldBytes,Files.readAllBytes(file)),"Upgrade does not rewrite legacy store on read");
            for(CodingProblem p:seeds) {
                if(p.id().equals("A02"))continue;
                CodingProblem restored=repo.problem(p.id()).orElseThrow();
                check(restored.constraints().equals(p.constraints()),"Legacy seed migrated: " + p.id());
                check(restored.tests().equals(p.tests()),"Legacy tests unchanged: " + p.id());
            }
            check(!repo.problem("A01").orElseThrow().published(),"Archived state retained");
            check(repo.problem("A02").orElseThrow().description().equals("Custom rewritten statement"),"Edited built-in untouched");
            check(repo.problem("legacy-custom").orElseThrow().equals(oldCustom),"Existing custom untouched");
            check(repo.problem("new-custom").orElseThrow().equals(newCustom),"New constraints restored");
            check(repo.submissions().size()==1,"Old submission preserved");
            AuthService auth = new AuthService(new FileAccountRepository(dir.resolve("accounts.bin")));
            register(auth,"202600001","Zara Test"); register(auth,"202600002","alice Test");
            register(auth,"202600003","Bob Test"); register(auth,"202600004","Alice Test");
            LearningService learning = new LearningService(auth,repo,new JudgeRunner());
            reject(learning::leaderboard,"signed-out ranking denied");
            reject(()->auth.leaderboardNames(Set.of("202600001")),"signed-out name lookup denied");
            repo.addSubmission(accepted("second","202600002","A01"));
            repo.addSubmission(accepted("third","202600003","B01"));
            repo.addSubmission(accepted("fourth","202600004","A01"));
            repo.addSubmission(accepted("duplicate-solve","202600001","A01"));
            repo.addSubmission(accepted("missing-account","202600009","A01"));
            auth.signIn("202600001",PASSWORD);
            List<ProgressSummary> ranks=learning.leaderboard();
            check(ranks.stream().map(ProgressSummary::studentName).toList().equals(List.of("Bob Test","alice Test","Alice Test","Unknown student","Zara Test")),"XP first, then names case-insensitively, with safe unknown name");
            check(ranks.stream().map(ProgressSummary::xp).toList().equals(List.of(30,10,10,10,10)),"XP unchanged");
            check(learning.myProgress().studentName().equals("Zara Test"),"Own display name");
            check(learning.myProgress().solved()==1 && learning.myProgress().submissions()==2,"Duplicate accepted solves still score once");
            check(auth.leaderboardNames(Set.of("202600001")).equals(Map.of("202600001","Zara Test")),"Only requested display names returned");
            auth.signOut();
            FileLearningRepository reopened=new FileLearningRepository(file);
            check(reopened.problem("A01").orElseThrow().constraints().equals(seeds.getFirst().constraints()),"Migrated constraints persist after normal save");
            check(reopened.submissions().size()==6,"All submissions persist");
            System.out.println("PASS: " + checks + " targeted regression checks (constraints, migration, names, ranking and persistence).");
        } finally {
            try(var paths=Files.walk(dir)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}
        }
    }
}
