package com.aqu.coding.auth.model;

public enum Role {
    USER("Student / User", "Student workspace"),
    COACH("Coach", "Coach workspace"),
    ADMINISTRATOR("Administrator", "Administration");

    private final String displayName;
    private final String workspaceName;

    Role(String displayName, String workspaceName) {
        this.displayName = displayName;
        this.workspaceName = workspaceName;
    }

    public String displayName() { return displayName; }
    public String workspaceName() { return workspaceName; }
}
