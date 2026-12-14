package com.aqu.coding.auth.cp;

/** Curated practice problem (external judge URL and/or built-in AQU Coding challenge ID). */
public record CpPracticeProblem(
        String id,
        String title,
        String platform,
        String url,
        String difficulty,
        String internalProblemId
) {
    public CpPracticeProblem {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Problem id required.");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Problem title required.");
        if (platform == null || platform.isBlank()) throw new IllegalArgumentException("Platform required.");
        if (url == null || !url.startsWith("https://")) throw new IllegalArgumentException("Problem URL must start with https://: " + url);
        if (difficulty == null || difficulty.isBlank()) throw new IllegalArgumentException("Problem difficulty required.");
        internalProblemId = internalProblemId == null ? "" : internalProblemId.trim();
    }

    public boolean hasInternalProblem() {
        return !internalProblemId.isEmpty();
    }
}
