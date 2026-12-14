package com.aqu.coding.auth.cp;

/** Classification of external learning materials linked in the CP curriculum. */
public enum ResourceType {
    ARTICLE("Article"),
    GUIDE("Guide Module"),
    DOCUMENTATION("Official Docs"),
    BOOK_CHAPTER("Handbook"),
    COURSE("Interactive Course");

    private final String displayName;

    ResourceType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() { return displayName; }
}
