package com.aqu.coding.auth.learning;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Executes locally authored Java, C++17 and Python 3 programs in child processes.
 * SECURITY: THIS IS NOT A SANDBOX. Resource/time limits cannot prevent filesystem or network access.
 * Never expose this local judge to untrusted remote users or public networks.
 */
public final class JudgeRunner {
    private static final long COMPILE_TIMEOUT_MS = 20_000;
    public static final long RUN_TIMEOUT_MS = 3_000;
    private static final int MAX_OUTPUT_BYTES = 48_000;
    private static final int MAX_SOURCE_CHARS = 20_000;
    private final String javac, java;
    private final boolean windows;

    public JudgeRunner() {
        windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        String suffix = windows ? ".exe" : "";
        Path bin = Path.of(System.getProperty("java.home"), "bin");
        javac = bin.resolve("javac" + suffix).toString();
        java = bin.resolve("java" + suffix).toString();
    }

    /** Preserves the original Java judge API for older callers. */
    public JudgeResult judge(String code, List<TestCase> tests) {
        return judge(ProgrammingLanguage.JAVA, code, tests);
    }

    public JudgeResult judge(ProgrammingLanguage language, String code, List<TestCase> tests) {
        Objects.requireNonNull(language, "language");
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Write code before running it.");
        if (code.length() > MAX_SOURCE_CHARS) throw new IllegalArgumentException("Source exceeds the 20,000 character limit.");
        if (tests == null || tests.isEmpty()) throw new IllegalArgumentException("No tests are configured.");
        Path scratch = null;
        long started = System.nanoTime();
        try {
            scratch = Files.createTempDirectory("aqu-judge-");
            Path source = scratch.resolve(language.filename());
            Files.writeString(source, code, StandardCharsets.UTF_8);
            List<String> command;
            if (language == ProgrammingLanguage.JAVA) {
                ProcessResult compiled = execute(List.of(javac, "-encoding", "UTF-8", "-d", scratch.toString(), source.toString()), scratch, "", COMPILE_TIMEOUT_MS);
                JudgeResult failure = compileFailure(compiled, tests.size(), started);
                if (failure != null) return failure;
                command = List.of(java, "-Xmx96m", "-XX:ActiveProcessorCount=1", "-Duser.home=" + scratch,
                    "-Djava.io.tmpdir=" + scratch, "-cp", scratch.toString(), "Main");
            } else if (language == ProgrammingLanguage.CPP) {
                Path binary = scratch.resolve(windows ? "main.exe" : "main");
                ProcessResult compiled;
                try {
                    compiled = execute(List.of("g++", "-std=c++17", "-O0", "-o", binary.toString(), source.toString()), scratch, "", COMPILE_TIMEOUT_MS);
                } catch (IOException ex) {
                    return result(Verdict.JUDGE_ERROR, 0, tests.size(), started, "C++17 requires g++ on PATH (install MinGW-w64 or MSYS2 on Windows). " + excerpt(ex.getMessage()));
                }
                JudgeResult failure = compileFailure(compiled, tests.size(), started);
                if (failure != null) return failure;
                command = List.of(binary.toString());
            } else {
                command = locatePython(scratch);
                if (command == null) return result(Verdict.JUDGE_ERROR, 0, tests.size(), started,
                    "Python 3 was not found. Install Python 3 and add it to PATH (or install the Windows py launcher).");
                ArrayList<String> syntaxCheck = new ArrayList<>(command);
                syntaxCheck.addAll(List.of("-I", "-B", "-c",
                    "from pathlib import Path; import sys; compile(Path(sys.argv[1]).read_text(encoding='utf-8'), sys.argv[1], 'exec')",
                    source.toString()));
                ProcessResult checked = execute(syntaxCheck, scratch, "", COMPILE_TIMEOUT_MS);
                JudgeResult failure = compileFailure(checked, tests.size(), started);
                if (failure != null) return failure;
                ArrayList<String> pythonCommand = new ArrayList<>(command);
                pythonCommand.add("-I");
                pythonCommand.add("-B");
                pythonCommand.add(source.toString());
                command = List.copyOf(pythonCommand);
            }
            int passed = 0;
            for (TestCase test : tests) {
                ProcessResult run = execute(command, scratch, test.input(), RUN_TIMEOUT_MS);
                if (run.limit) return result(Verdict.OUTPUT_LIMIT, passed, tests.size(), started, "Output exceeded 48 KB on test " + (passed + 1) + ".");
                if (run.timedOut) return result(Verdict.TIME_LIMIT, passed, tests.size(), started, "Execution exceeded 3 seconds on test " + (passed + 1) + ".");
                if (run.exit != 0) return result(Verdict.RUNTIME_ERROR, passed, tests.size(), started, "Program exited with code " + run.exit + ": " + excerpt(run.output));
                if (!normalize(run.output).equals(normalize(test.expected()))) {
                    String detail = test.sample() ? "Expected: " + excerpt(test.expected()) + " | Received: " + excerpt(run.output)
                        : "A hidden test did not match the expected output.";
                    return result(Verdict.WRONG_ANSWER, passed, tests.size(), started, "Failed test " + (passed + 1) + ". " + detail);
                }
                passed++;
            }
            return result(Verdict.ACCEPTED, passed, tests.size(), started, "All " + passed + " tests passed.");
        } catch (IOException ex) {
            return result(Verdict.JUDGE_ERROR, 0, tests.size(), started,
                "Could not start " + language.displayName() + " tools. Check that the required compiler/interpreter is installed. " + excerpt(ex.getMessage()));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return result(Verdict.JUDGE_ERROR, 0, tests.size(), started, "Judging interrupted.");
        } finally {
            if (scratch != null) clearDirectory(scratch);
        }
    }

    private static JudgeResult compileFailure(ProcessResult result, int total, long started) {
        if (result.limit) return result(Verdict.OUTPUT_LIMIT, 0, total, started, "Compiler output exceeded 48 KB.");
        if (result.timedOut) return result(Verdict.TIME_LIMIT, 0, total, started, "Compilation exceeded 20 seconds.");
        if (result.exit != 0) return result(Verdict.COMPILE_ERROR, 0, total, started, "Compiler: " + excerpt(result.output));
        return null;
    }

    private List<String> locatePython(Path directory) throws InterruptedException {
        // Windows py launcher avoids the Microsoft Store `python.exe` alias.
        List<List<String>> candidates = windows ? List.of(List.of("py", "-3"), List.of("python"), List.of("python3"))
            : List.of(List.of("python3"), List.of("python"));
        for (List<String> candidate : candidates) {
            try {
                ArrayList<String> check = new ArrayList<>(candidate);
                check.add("-c");
                check.add("import sys; print(sys.version_info.major)");
                ProcessResult status = execute(check, directory, "", 1_500);
                if (!status.timedOut && status.exit == 0 && status.output.strip().equals("3")) return candidate;
            } catch (IOException ignored) {
                // Try another executable.
            }
        }
        return null;
    }

    private static JudgeResult result(Verdict status, int passed, int total, long began, String message) {
        return new JudgeResult(status, passed, total, Duration.ofNanos(System.nanoTime() - began).toMillis(), message);
    }
    private static String normalize(String output) {
        String x = output.replace("\r\n", "\n").replace('\r', '\n');
        StringBuilder b = new StringBuilder();
        for (String line : x.split("\n", -1)) b.append(line.replaceFirst("[\\t ]+$", "")).append('\n');
        return b.toString().stripTrailing();
    }
    private static String excerpt(String str) {
        if (str == null) return "";
        String x = str.replaceAll("[\\p{Cntrl}&&[^\\r\\n\\t]]", " ").strip();
        return x.length() <= 350 ? x : x.substring(0, 350) + " ...";
    }

    private static ProcessResult execute(List<String> command, Path workingDirectory, String stdin, long timeoutMs)
            throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command).directory(workingDirectory.toFile()).redirectErrorStream(true);
        Process p = builder.start();
        AtomicBoolean overflow = new AtomicBoolean();
        ExecutorService reader = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "aqu-judge-output"); t.setDaemon(true); return t;
        });
        Future<byte[]> read = reader.submit(() -> {
            try (InputStream stream = p.getInputStream(); ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
                byte[] chunk = new byte[4096]; int count;
                while ((count = stream.read(chunk)) != -1) {
                    if (buffer.size() + count > MAX_OUTPUT_BYTES) { overflow.set(true); p.destroyForcibly(); break; }
                    buffer.write(chunk, 0, count);
                }
                return buffer.toByteArray();
            }
        });
        try {
            try (OutputStream out = p.getOutputStream()) {
                if (!stdin.isEmpty()) out.write(stdin.getBytes(StandardCharsets.UTF_8));
            } catch (IOException ignored) { /* Process may have exited before consuming stdin. */ }
            boolean finished = p.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
            if (!finished) { p.destroyForcibly(); p.waitFor(1500, TimeUnit.MILLISECONDS); }
            byte[] bytes;
            try { bytes = read.get(2000, TimeUnit.MILLISECONDS); }
            catch (ExecutionException | TimeoutException ex) { read.cancel(true); bytes = new byte[0]; }
            return new ProcessResult(finished ? p.exitValue() : -1, new String(bytes, StandardCharsets.UTF_8), !finished, overflow.get());
        } finally {
            if (p.isAlive()) p.destroyForcibly();
            reader.shutdownNow();
        }
    }
    private static void clearDirectory(Path dir) {
        try (var walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(file -> { try { Files.deleteIfExists(file); } catch (IOException ignored) {} });
        } catch (IOException ignored) {}
    }
    private record ProcessResult(int exit, String output, boolean timedOut, boolean limit) {}
}
