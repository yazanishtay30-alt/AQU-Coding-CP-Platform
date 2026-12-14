package com.aqu.coding.auth.cp;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** Serializable per-topic study state for a single student. */
public record CpTopicProgress(
        TopicStatus status,
        Set<String> completedResources,
        Set<String> completedProblems
) implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    public CpTopicProgress {
        Objects.requireNonNull(status);
        completedResources = Set.copyOf(completedResources);
        completedProblems = Set.copyOf(completedProblems);
    }

    public static CpTopicProgress empty() {
        return new CpTopicProgress(TopicStatus.NOT_STARTED, Set.of(), Set.of());
    }

    public CpTopicProgress withStatus(TopicStatus next) {
        return new CpTopicProgress(Objects.requireNonNull(next), completedResources, completedProblems);
    }

    public CpTopicProgress toggleResource(String resourceId) {
        Set<String> next = new LinkedHashSet<>(completedResources);
        if (!next.add(resourceId)) next.remove(resourceId);
        TopicStatus updated = status;
        if (status == TopicStatus.NOT_STARTED && !next.isEmpty()) {
            updated = TopicStatus.LEARNING;
        }
        return new CpTopicProgress(updated, next, completedProblems);
    }

    public CpTopicProgress toggleProblem(String problemId) {
        Set<String> next = new LinkedHashSet<>(completedProblems);
        if (!next.add(problemId)) next.remove(problemId);
        TopicStatus updated = status;
        if ((status == TopicStatus.NOT_STARTED || status == TopicStatus.LEARNING) && !next.isEmpty()) {
            updated = TopicStatus.PRACTICING;
        }
        return new CpTopicProgress(updated, completedResources, next);
    }
}
