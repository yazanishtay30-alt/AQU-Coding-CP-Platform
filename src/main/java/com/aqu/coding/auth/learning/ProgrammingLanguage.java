package com.aqu.coding.auth.learning;

/** Supported languages for local compilation and judging. */
public enum ProgrammingLanguage {
    JAVA("Java 21", "Main.java", ".java"),
    CPP("C++17", "main.cpp", ".cpp"),
    PYTHON("Python 3", "main.py", ".py");

    private final String displayName;
    private final String filename;
    private final String extension;

    ProgrammingLanguage(String displayName, String filename, String extension) {
        this.displayName = displayName;
        this.filename = filename;
        this.extension = extension;
    }
    public String displayName() { return displayName; }
    public String filename() { return filename; }
    public String extension() { return extension; }
    @Override public String toString() { return displayName; }
}
