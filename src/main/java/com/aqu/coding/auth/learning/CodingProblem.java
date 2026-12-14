package com.aqu.coding.auth.learning;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record CodingProblem(String id, String title, String topic, Difficulty difficulty,
                            String description, String starterCode, List<TestCase> tests,
                            String authorId, boolean published, Instant createdAt) {
    public CodingProblem {
        Objects.requireNonNull(id); Objects.requireNonNull(title); Objects.requireNonNull(topic);
        Objects.requireNonNull(difficulty); Objects.requireNonNull(description);
        Objects.requireNonNull(starterCode); Objects.requireNonNull(tests);
        Objects.requireNonNull(authorId); Objects.requireNonNull(createdAt);
        if (!id.matches("[A-Za-z0-9-]{1,50}")) throw new IllegalArgumentException("Invalid problem ID.");
        if (title.isBlank() || title.length() > 90) throw new IllegalArgumentException("Title must be 1-90 characters.");
        if (topic.isBlank() || topic.length() > 50) throw new IllegalArgumentException("Topic must be 1-50 characters.");
        if (description.isBlank() || description.length() > 5000) throw new IllegalArgumentException("Description must be 1-5000 characters.");
        if (starterCode.length() > 9000) throw new IllegalArgumentException("Starter code is too long.");
        tests = List.copyOf(tests);
        if (tests.size() < 2 || tests.size() > 15) throw new IllegalArgumentException("Provide 2-15 test cases.");
        if (tests.stream().noneMatch(TestCase::sample)) throw new IllegalArgumentException("At least one sample test is required.");
        if (tests.stream().allMatch(TestCase::sample)) throw new IllegalArgumentException("At least one hidden test is required.");
    }
    private static final String CONSTRAINTS_SECTION = "\n\nConstraints:\n";

    /** The statement and constraints share the existing persisted description field. */
    public String statement() {
        int start = description.lastIndexOf(CONSTRAINTS_SECTION);
        return start < 0 ? description : description.substring(0, start);
    }
    public String constraints() {
        int start = description.lastIndexOf(CONSTRAINTS_SECTION);
        return start < 0 ? "" : description.substring(start + CONSTRAINTS_SECTION.length()).strip();
    }
    public static String describe(String statement, String constraints) {
        Objects.requireNonNull(statement);
        Objects.requireNonNull(constraints);
        if (statement.isBlank()) throw new IllegalArgumentException("Enter the problem description.");
        if (constraints.isBlank()) throw new IllegalArgumentException("Enter the input constraints before saving.");
        if (statement.contains(CONSTRAINTS_SECTION) || constraints.contains(CONSTRAINTS_SECTION))
            throw new IllegalArgumentException("Use the separate constraints field for input limits.");
        return statement.strip() + CONSTRAINTS_SECTION + constraints.strip();
    }
    public CodingProblem withConstraints(String limits) {
        return new CodingProblem(id,title,topic,difficulty,describe(statement(), limits),starterCode,tests,authorId,published,createdAt);
    }
    public CodingProblem withPublished(boolean state) {
        return new CodingProblem(id,title,topic,difficulty,description,starterCode,tests,authorId,state,createdAt);
    }
    public CodingProblem withContent(String newTitle,String newTopic,Difficulty newDifficulty,
                                     String newDescription,String newStarter,List<TestCase> newTests) {
        return new CodingProblem(id,newTitle,newTopic,newDifficulty,newDescription,newStarter,newTests,authorId,published,createdAt);
    }
    public List<TestCase> samples() { return tests.stream().filter(TestCase::sample).toList(); }
}
