package com.aqu.coding.auth.cp;

import java.util.Objects;

/** Verified external learning resource attached to a CP topic. */
public record CpResource(
        String id,
        String title,
        String source,
        String url,
        ResourceType type,
        String difficulty,
        String relatedTopic,
        String summary
) {
    public CpResource {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Resource id required.");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Resource title required.");
        if (source == null || source.isBlank()) throw new IllegalArgumentException("Resource source required.");
        if (url == null || !url.startsWith("https://")) throw new IllegalArgumentException("Resource URL must start with https://: " + url);
        Objects.requireNonNull(type);
        if (difficulty == null || difficulty.isBlank()) throw new IllegalArgumentException("Resource difficulty required.");
        if (relatedTopic == null || relatedTopic.isBlank()) throw new IllegalArgumentException("Related topic required.");
        summary = summary == null ? "" : summary.trim();
    }
}
