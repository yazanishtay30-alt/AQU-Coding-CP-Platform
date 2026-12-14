package com.aqu.coding.auth.learning;
public record ProgressSummary(String studentId, int solved, int submissions, int xp, String studentName) {
    public ProgressSummary(String studentId, int solved, int submissions, int xp) {
        this(studentId, solved, submissions, xp, "Unknown student");
    }
}
