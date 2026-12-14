package com.aqu.coding.auth.learning;

public enum Verdict {
    ACCEPTED("Accepted"), WRONG_ANSWER("Wrong Answer"), COMPILE_ERROR("Compilation Error"),
    RUNTIME_ERROR("Runtime Error"), TIME_LIMIT("Time Limit"), OUTPUT_LIMIT("Output Limit"),
    JUDGE_ERROR("Judge Error");
    private final String display;
    Verdict(String display) { this.display = display; }
    public String displayName() { return display; }
}
