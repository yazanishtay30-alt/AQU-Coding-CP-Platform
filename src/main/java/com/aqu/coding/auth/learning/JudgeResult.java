package com.aqu.coding.auth.learning;
import java.util.Objects;
public record JudgeResult(Verdict verdict, int passed, int total, long runtimeMillis, String message) {
    public JudgeResult {
        Objects.requireNonNull(verdict); Objects.requireNonNull(message);
        if (passed < 0 || total < 0 || passed > total) throw new IllegalArgumentException("Invalid results.");
    }
}
