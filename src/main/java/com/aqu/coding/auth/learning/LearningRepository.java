package com.aqu.coding.auth.learning;
import java.util.*;
public interface LearningRepository {
    List<CodingProblem> problems();
    Optional<CodingProblem> problem(String id);
    void create(CodingProblem problem);
    void update(CodingProblem problem);
    List<Submission> submissions();
    void addSubmission(Submission submission);
}
