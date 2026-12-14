package com.aqu.coding.auth;

import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import com.aqu.coding.auth.storage.*;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

/** Integration checks for Java/C++/Python judging, draft separation, and database migration. */
public final class MultiLanguageTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }
    private static void deleteTree(Path root) throws IOException {
        try (var walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ignored) {}
            });
        }
    }
    public static void main(String[] ignored) throws Exception {
        Path root = Files.createTempDirectory("aqu-multilang-test-");
        try {
            JudgeRunner judge = new JudgeRunner();
            List<TestCase> tests = List.of(new TestCase("2 3\n", "5", true), new TestCase("-9 5\n", "-4", false));
            String java = "import java.util.*; public class Main { public static void main(String[] a) { Scanner s=new Scanner(System.in); System.out.println(s.nextLong()+s.nextLong()); }}";
            String cpp = "#include <iostream>\nint main() {long long a,b; std::cin>>a>>b; std::cout<<a+b<<'\\n';}";
            String python = "a, b = map(int, input().split())\nprint(a+b)\n";
            check(judge.judge(ProgrammingLanguage.JAVA, java, tests).verdict() == Verdict.ACCEPTED, "Java accepted");
            check(judge.judge(ProgrammingLanguage.CPP, cpp, tests).verdict() == Verdict.ACCEPTED, "C++ accepted");
            check(judge.judge(ProgrammingLanguage.PYTHON, python, tests).verdict() == Verdict.ACCEPTED, "Python accepted");
            check(judge.judge(ProgrammingLanguage.CPP, "int main(){", tests).verdict() == Verdict.COMPILE_ERROR, "C++ syntax errors");
            check(judge.judge(ProgrammingLanguage.PYTHON, "if :\n", tests).verdict() == Verdict.COMPILE_ERROR, "Python syntax errors");
            check(judge.judge(ProgrammingLanguage.PYTHON, "print(999)", tests).verdict() == Verdict.WRONG_ANSWER, "Python wrong answer");
            check(judge.judge(ProgrammingLanguage.CPP, "int main(){while(true){}}", tests).verdict() == Verdict.TIME_LIMIT, "C++ timeout");
            check(judge.judge(ProgrammingLanguage.PYTHON, "while True: pass", tests).verdict() == Verdict.TIME_LIMIT, "Python timeout");
            check(ProgrammingLanguage.CPP.filename().equals("main.cpp") && ProgrammingLanguage.PYTHON.filename().equals("main.py"), "file extensions");
            DraftStore store = new DraftStore(root.resolve("drafts"));
            store.save("202600111", "A01", ProgrammingLanguage.JAVA, java);
            store.save("202600111", "A01", ProgrammingLanguage.CPP, cpp);
            store.save("202600111", "A01", ProgrammingLanguage.PYTHON, python);
            check(store.load("202600111", "A01", java).equals(java), "legacy Java draft method");
            check(store.load("202600111", "A01", ProgrammingLanguage.CPP, "").equals(cpp), "C++ draft isolated");
            check(store.load("202600111", "A01", ProgrammingLanguage.PYTHON, "").equals(python), "Python draft isolated");

            AuthService auth = new AuthService(new FileAccountRepository(root.resolve("users.bin")));
            auth.register(Role.USER, "202600111", "Student Example", "Password123".toCharArray(),
                    "Password123".toCharArray(), new char[0], null);
            auth.signIn("202600111", "Password123".toCharArray());
            Path database = root.resolve("learning.bin");
            LearningService learn = new LearningService(auth, new FileLearningRepository(database), judge);
            check(learn.runSamples("A01", cpp, ProgrammingLanguage.CPP).verdict() == Verdict.ACCEPTED, "C++ samples via service");
            check(learn.submit("A01", cpp, ProgrammingLanguage.CPP).result().verdict() == Verdict.ACCEPTED, "C++ full submit");
            check(learn.submit("A01", python, ProgrammingLanguage.PYTHON).result().verdict() == Verdict.ACCEPTED, "Python full submit");
            check(learn.myProgress().solved() == 1 && learn.myProgress().xp() == 10, "cross language XP once");
            List<Submission> history = learn.mySubmissions();
            check(history.size() == 2 && history.get(0).language() == ProgrammingLanguage.PYTHON, "language in history");
            new FileLearningRepository(database);
            check(new FileLearningRepository(database).submissions().stream().anyMatch(s -> s.language() == ProgrammingLanguage.CPP), "C++ language persisted");
            check(new FileLearningRepository(database).submissions().stream().anyMatch(s -> s.language() == ProgrammingLanguage.PYTHON), "Python language persisted");

            // Construct a v1 file with one existing submission and verify backward-compatible read.
            Path old = root.resolve("legacy.bin");
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(old)))) {
                out.writeInt(0x4151554c); out.writeInt(1);
                List<CodingProblem> problems = SeedCatalog.initialProblems();
                out.writeInt(problems.size());
                for (CodingProblem p : problems) {
                    out.writeUTF(p.id());out.writeUTF(p.title());out.writeUTF(p.topic());out.writeUTF(p.difficulty().name());
                    out.writeUTF(p.description());out.writeUTF(p.starterCode());out.writeUTF(p.authorId());
                    out.writeBoolean(p.published());out.writeLong(p.createdAt().toEpochMilli());out.writeInt(p.tests().size());
                    for (TestCase t : p.tests()) {out.writeUTF(t.input());out.writeUTF(t.expected());out.writeBoolean(t.sample());}
                }
                out.writeInt(1);
                out.writeUTF("legacy-id");out.writeUTF("202600111");out.writeUTF("A01");out.writeUTF(java);
                out.writeUTF(Verdict.ACCEPTED.name());out.writeInt(5);out.writeInt(5);out.writeLong(800);
                out.writeUTF("All tests passed.");out.writeLong(Instant.now().toEpochMilli());
            }
            FileLearningRepository upgraded = new FileLearningRepository(old);
            check(upgraded.submissions().get(0).language() == ProgrammingLanguage.JAVA, "legacy v1 automatically interpreted as Java");
            upgraded.addSubmission(new Submission("new-id", "202600111", "A01", python,
                judge.judge(ProgrammingLanguage.PYTHON, python, tests), Instant.now(), ProgrammingLanguage.PYTHON));
            check(new FileLearningRepository(old).submissions().get(0).language() == ProgrammingLanguage.JAVA, "v1 to v2 save migration preserves existing Java");
            check(new FileLearningRepository(old).submissions().get(1).language() == ProgrammingLanguage.PYTHON, "v2 migration retains new languages");
            System.out.println("PASS: " + checks + " multi-language, persistence and migration checks.");
        } finally { deleteTree(root); }
    }
}
