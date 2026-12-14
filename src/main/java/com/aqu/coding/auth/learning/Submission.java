package com.aqu.coding.auth.learning;
import java.time.Instant;
import java.util.Objects;
public record Submission(String id, String studentId, String problemId, String sourceCode,
                         JudgeResult result, Instant createdAt, ProgrammingLanguage language) {
    public Submission(String id, String studentId, String problemId, String sourceCode, JudgeResult result, Instant createdAt) {
        this(id, studentId, problemId, sourceCode, result, createdAt, ProgrammingLanguage.JAVA);
    }
    public Submission {
        Objects.requireNonNull(id); Objects.requireNonNull(studentId); Objects.requireNonNull(problemId);
        Objects.requireNonNull(sourceCode); Objects.requireNonNull(result); Objects.requireNonNull(createdAt); Objects.requireNonNull(language);
        if (sourceCode.length() > 20000) throw new IllegalArgumentException("Source code is too long.");
    }
}
