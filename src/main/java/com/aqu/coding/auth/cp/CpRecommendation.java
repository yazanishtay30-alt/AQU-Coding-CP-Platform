package com.aqu.coding.auth.cp;

import java.util.List;

/** Output of the "What should I learn next?" recommendation engine. */
public final class CpRecommendation {
    private CpRecommendation() { }

    public record Candidate(
            CpTopic topic,
            int score,
            String primaryReason,
            List<String> tags,
            boolean weakArea
    ) {
        public Candidate {
            tags = List.copyOf(tags);
        }
    }

    public record Plan(
            Candidate topPick,
            List<Candidate> alternatives,
            int completedTopics,
            int totalTopics,
            int solvedProblems
    ) {
        public Plan {
            alternatives = List.copyOf(alternatives);
        }
    }
}
