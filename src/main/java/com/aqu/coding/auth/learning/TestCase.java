package com.aqu.coding.auth.learning;

import java.util.Objects;
public record TestCase(String input, String expected, boolean sample) {
    public TestCase {
        Objects.requireNonNull(input);
        Objects.requireNonNull(expected);
        if (input.length() > 2500 || expected.length() > 4000) throw new IllegalArgumentException("Test case input/output is too long.");
    }
}
