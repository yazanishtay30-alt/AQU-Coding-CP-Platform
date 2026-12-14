package com.aqu.coding.auth;

import com.aqu.coding.auth.config.AuthConfig;
import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/** Runs without UI, JUnit, Maven downloads, or external dependencies. */
public final class LearningPlatformTest {
    private static int checks;
    private static void check(boolean yes,String label){if(!yes)throw new AssertionError(label);checks++;}
    private static void reject(Runnable operation,String label){
        try{operation.run();throw new AssertionError("Did not reject: "+label);}
        catch(IllegalArgumentException|SecurityException|AuthException expected){checks++;}
    }
    private static String code(String body){return "import java.util.*; public class Main { public static void main(String[] args) { Scanner sc=new Scanner(System.in); "+body+" } }";}
    private static final String PASS="Password123";
    private static void register(AuthService auth,Role role,String id,String code){
        auth.register(role,id,"Example Student",PASS.toCharArray(),PASS.toCharArray(),code.toCharArray(),null);
    }
    public static void main(String[]args)throws Exception{
        Path dir=Files.createTempDirectory("aqu-learning-tests-");
        try {
            Path accounts=dir.resolve("users.bin"),learningPath=dir.resolve("learning.bin");
            AuthService auth=new AuthService(new FileAccountRepository(accounts));
            FileLearningRepository repo=new FileLearningRepository(learningPath);
            LearningService learn=new LearningService(auth,repo,new JudgeRunner());
            DraftStore drafts=new DraftStore(dir.resolve("drafts"));
            check(repo.problems().size()==36,"36 curated problems");
            check(repo.problems().stream().mapToInt(p->p.tests().size()).sum()==161,"161 curated public and hidden tests");
            check(repo.problems().stream().allMatch(p->p.samples().size()>=1 && p.tests().size()>p.samples().size()),"all challenges have hidden tests");
            reject(learn::catalog,"catalog requires login");
            reject(learn::leaderboard,"leaderboard requires login");
            reject(learn::editableProblems,"authoring requires login");
            register(auth,Role.USER,"202600001","");
            register(auth,Role.USER,"202600002","");
            register(auth,Role.COACH,"202600003","676767");
            register(auth,Role.ADMINISTRATOR,"202600004","0000");
            auth.signIn("202600001",PASS.toCharArray());
            check(learn.catalog().size()==36,"student sees all published problems");
            reject(learn::editableProblems,"student cannot edit challenges");
            reject(()->learn.create("Bad","Basics",Difficulty.EASY,"Statement","starter",List.of(
                    new TestCase("1","1",true),new TestCase("2","2",false))),"student cannot create problems");
            reject(learn::reviewSubmissions,"student cannot review others' work");
            String sum=code("long a=sc.nextLong(),b=sc.nextLong();System.out.println(a+b);");
            check(learn.runSamples("A01",sum).verdict()==Verdict.ACCEPTED,"sample-run passes");
            check(learn.mySubmissions().isEmpty(),"running samples does not persist");
            Submission first=learn.submit("A01",sum);
            check(first.result().verdict()==Verdict.ACCEPTED,"full submission passes all hidden tests");
            check(first.result().total()==5,"5 expected cases");
            check(learn.myProgress().solved()==1 && learn.myProgress().xp()==10,"progress counts accepted once");
            learn.submit("A01",sum);
            check(learn.myProgress().solved()==1 && learn.myProgress().submissions()==2,"accepted twice only earns points once");
            String wrong=code("System.out.println(0);");
            Submission fail=learn.submit("A02",wrong);
            check(fail.result().verdict()==Verdict.WRONG_ANSWER,"wrong answer detected");
            check(!learn.solvedProblemIds().contains("A02"),"wrong answer is not solved");
            String syntax="public class Main { public static void main(String[] a) { error; } }";
            check(learn.runSamples("A01",syntax).verdict()==Verdict.COMPILE_ERROR,"compile error detected");
            String runtime="public class Main { public static void main(String[] a){ throw new RuntimeException(\"failure\"); } }";
            check(learn.runSamples("A01",runtime).verdict()==Verdict.RUNTIME_ERROR,"runtime error detected");
            check(learn.runSamples("A01","public class Main { public static void main(String[] a){while(true){} } }").verdict()==Verdict.TIME_LIMIT,
                    "infinite loop timed out");
            check(learn.runSamples("A01","public class Main { public static void main(String[] a){while(true)System.out.println(\"aaa\"); } }").verdict()==Verdict.OUTPUT_LIMIT,
                    "output flood is stopped");
            reject(()->learn.submit("A01",""),"empty solution blocked");
            reject(()->learn.submit("A01","a".repeat(20_001)),"large solution blocked");
            String maxsub=code("int a=sc.nextInt(),b=sc.nextInt(),c=sc.nextInt();System.out.println(Math.max(a,Math.max(b,c)));");
            check(learn.submit("A02",maxsub).result().verdict()==Verdict.ACCEPTED,"A02 model solution accepted");
            String factorial=code("int n=sc.nextInt();long f=1;for(int i=2;i<=n;i++)f*=i;System.out.println(f);");
            check(learn.submit("A04",factorial).result().verdict()==Verdict.ACCEPTED,"factorial full tests accepted");
            String kadane=code("int n=sc.nextInt();long sum=sc.nextLong(),best=sum;for(int i=1;i<n;i++){long x=sc.nextLong();sum=Math.max(x,sum+x);best=Math.max(best,sum);}System.out.println(best);");
            check(learn.submit("B10",kadane).result().verdict()==Verdict.ACCEPTED,"medium dynamic programming full tests accepted");
            String lcs=code("String a=sc.next(),b=sc.next();int[][] d=new int[a.length()+1][b.length()+1];for(int i=1;i<=a.length();i++)for(int j=1;j<=b.length();j++)d[i][j]=(a.charAt(i-1)==b.charAt(j-1)?d[i-1][j-1]+1:Math.max(d[i-1][j],d[i][j-1]));System.out.println(d[a.length()][b.length()]);");
            check(learn.submit("C02",lcs).result().verdict()==Verdict.ACCEPTED,"hard dynamic programming full tests accepted");
            check(learn.myProgress().solved()==5,"five unique challenges accepted");
            check(learn.myProgress().xp()==10*3+30+70,"correct XP calculation");
            check(learn.mySubmissions().size()==7,"seven saved submissions");
            drafts.save("202600001","A01",sum);
            check(drafts.load("202600001","A01","none").equals(sum),"draft persisted");
            check(drafts.load("202600001","A03","new template").equals("new template"),"draft fallback");
            reject(()->drafts.save("../../tmp","A01","x"),"draft path traversal blocked");
            check(learn.submissionDetails(first.id()).isPresent(),"owner can read own submission");
            check(learn.leaderboard().get(0).studentId().equals("202600001"),"leaderboard by points");
            auth.signOut();
            reject(learn::catalog,"catalog denied after signout");
            reject(learn::mySubmissions,"history denied after signout");
            reject(()->learn.submit("A01",sum),"judging denied after signout");
            auth.signIn("202600002",PASS.toCharArray());
            check(learn.mySubmissions().isEmpty(),"users cannot see other users' history");
            check(learn.submissionDetails(first.id()).isEmpty(),"users cannot inspect other users' source code");
            check(learn.myProgress().xp()==0,"student progress isolated");
            auth.signOut();
            auth.signIn("202600003",PASS.toCharArray());
            check(learn.editableProblems().isEmpty(),"coach cannot modify built-in system tasks");
            reject(()->learn.setPublished("A01",false),"coach cannot archive system task");
            reject(()->learn.edit("A01","Title","Math",Difficulty.EASY,"desc","starter",List.of(
                    new TestCase("1","1",true),new TestCase("2","2",false))),"coach cannot change system task");
            CodingProblem custom=learn.create("Triple Input","Basics",Difficulty.EASY,
                    "Read integer X. Print 3*X.","public class Main { public static void main(String[] args) {} }",
                    List.of(new TestCase("3\n","9",true),new TestCase("0\n","0",true),new TestCase("-2\n","-6",false)));
            check(custom.authorId().equals("202600003"),"coach author recorded");
            check(learn.editableProblems().size()==1,"coach sees authored problem");
            check(learn.reviewSubmissions().isEmpty(),"coach has no submissions yet");
            learn.edit(custom.id(),"Triple X","Basics",Difficulty.EASY,"Read X. Print three times X.",custom.starterCode(),custom.tests());
            check(learn.findVisible(custom.id()).title().equals("Triple X"),"coach editing persists");
            learn.setPublished(custom.id(),false);
            check(learn.catalog().size()==36,"unpublished not listed in catalog");
            auth.signOut();
            auth.signIn("202600002",PASS.toCharArray());
            reject(()->learn.findVisible(custom.id()),"student cannot see hidden task");
            auth.signOut();
            auth.signIn("202600003",PASS.toCharArray());
            learn.setPublished(custom.id(),true);auth.signOut();
            auth.signIn("202600002",PASS.toCharArray());
            String triple=code("System.out.println(sc.nextLong()*3);");
            check(learn.submit(custom.id(),triple).result().verdict()==Verdict.ACCEPTED,"coach authored test suite works");
            auth.signOut();auth.signIn("202600003",PASS.toCharArray());
            check(learn.reviewSubmissions().size()==1,"coach sees only own task submissions");
            check(learn.submissionDetails(first.id()).isEmpty(),"coach cannot inspect other coaches/system tasks");
            check(learn.submissionDetails(learn.reviewSubmissions().get(0).id()).isPresent(),"coach can inspect assigned task");
            reject(()->learn.submit("A01",sum),"coach cannot submit as student");
            auth.signOut();auth.signIn("202600004",PASS.toCharArray());
            check(learn.editableProblems().size()==37,"administrator sees all tasks");
            check(learn.reviewSubmissions().size()==8,"administrator sees all local submissions");
            check(learn.submissionDetails(first.id()).isPresent(),"administrator can inspect all submission code");
            auth.changeAccountRole("202600002",Role.COACH);
            check(new FileAccountRepository(accounts).find("202600002").orElseThrow().role()==Role.COACH,"admin role change saved");
            reject(()->auth.changeAccountRole("202600004",Role.USER),"administrator cannot demote self");
            auth.signOut();auth.signIn("202600002",PASS.toCharArray());
            check(auth.requireUser().role()==Role.COACH,"modified role takes effect after login");
            auth.signOut();
            FileLearningRepository restored=new FileLearningRepository(learningPath);
            check(restored.problems().size()==37,"published problems persisted");
            check(restored.submissions().size()==8,"submission history persisted");
            check(restored.problem(custom.id()).isPresent(),"coach-created task persisted");
            // A signed-out user may not save an in-flight judge result.
            auth.signIn("202600001",PASS.toCharArray());
            ExecutorService pool=Executors.newSingleThreadExecutor();
            CountDownLatch started=new CountDownLatch(1);
            Future<Boolean> task=pool.submit(()->{
                started.countDown();
                try{learn.submit("A01", "public class Main {public static void main(String[] a){try{Thread.sleep(1000);}catch(Exception e){}System.out.println(0);}}");return false;}
                catch(AuthException expected){return true;}
            });
            started.await();Thread.sleep(120);auth.signOut();
            check(task.get(15,TimeUnit.SECONDS),"in-flight result denied after sign-out");
            pool.shutdownNow();
            check(new FileLearningRepository(learningPath).submissions().size()==8,"no post-logout submission saved");
            Path corrupted=dir.resolve("corrupt.bin");Files.write(corrupted,new byte[]{1,2,3});
            try {new FileLearningRepository(corrupted);throw new AssertionError("corrupt data loaded");}
            catch(IllegalStateException expected){checks++;}
            System.out.println("PASS "+checks+" integrated learning tests: auth, role gates, challenge library, judge, drafts, progress, editor data, persistence, session race, corrupted storage.");
        } finally {
            try(var walk=Files.walk(dir)){walk.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}
        }
    }
}
