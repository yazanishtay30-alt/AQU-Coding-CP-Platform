package com.aqu.coding.auth.cp;

import java.util.List;
import java.util.Objects;

/** Complete self-contained Competitive Programming topic module. */
public record CpTopic(
        String id,
        String code,
        String name,
        CpLevel level,
        String difficultyLabel,
        String shortExplanation,
        List<String> coreConcepts,
        List<CpResource> resources,
        List<CpPracticeProblem> problems,
        int suggestedProblemCount,
        List<String> prerequisites,
        List<String> learningOutcomes,
        List<String> commonMistakes,
        String optionalAdvancedMaterial,
        int trackLane
) {
    public CpTopic {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Topic id required.");
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Topic code required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Topic name required.");
        Objects.requireNonNull(level);
        if (difficultyLabel == null || difficultyLabel.isBlank()) throw new IllegalArgumentException("Difficulty label required.");
        if (shortExplanation == null || shortExplanation.isBlank()) throw new IllegalArgumentException("Short explanation required.");
        coreConcepts = List.copyOf(coreConcepts);
        resources = List.copyOf(resources);
        problems = List.copyOf(problems);
        prerequisites = List.copyOf(prerequisites);
        learningOutcomes = List.copyOf(learningOutcomes);
        commonMistakes = List.copyOf(commonMistakes);
        if (coreConcepts.isEmpty()) throw new IllegalArgumentException("Core concepts required for " + id);
        if (resources.isEmpty()) throw new IllegalArgumentException("At least one verified resource required for " + id);
        if (problems.isEmpty()) throw new IllegalArgumentException("At least one practice problem required for " + id);
        if (suggestedProblemCount < 1) throw new IllegalArgumentException("Suggested problem count must be >= 1 for " + id);
        if (learningOutcomes.isEmpty()) throw new IllegalArgumentException("Learning outcomes required for " + id);
        if (commonMistakes.isEmpty()) throw new IllegalArgumentException("Common mistakes required for " + id);
        optionalAdvancedMaterial = optionalAdvancedMaterial == null ? "" : optionalAdvancedMaterial.trim();
    }
}
