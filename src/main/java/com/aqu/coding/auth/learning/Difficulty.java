package com.aqu.coding.auth.learning;

public enum Difficulty {
    EASY(10), MEDIUM(30), HARD(70);
    private final int points;
    Difficulty(int points) { this.points = points; }
    public int points() { return points; }
}
