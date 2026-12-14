package com.aqu.coding.auth.cp;

/** Student progression state for each Competitive Programming topic. */
public enum TopicStatus {
    NOT_STARTED("Not started"),
    LEARNING("Learning"),
    PRACTICING("Practicing"),
    COMPLETED("Completed"),
    MASTERED("Mastered");

    private final String displayName;

    TopicStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() { return displayName; }

    public boolean isDone() {
        return this == COMPLETED || this == MASTERED;
    }

    @Override public String toString() { return displayName; }
}
