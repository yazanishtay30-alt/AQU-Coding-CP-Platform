package com.aqu.coding.auth.cp;

/** Structured mastery tiers from absolute beginner to Codeforces/ICPC competitor. */
public enum CpLevel {
    LEVEL_0(0, "Level 0", "Programming Foundations", "Variables, control flow, arrays, debugging, and complexity basics."),
    LEVEL_1(1, "Level 1", "Beginner CP", "Problem solving, sorting, searching, prefix sums, two pointers, and basic math."),
    LEVEL_2(2, "Level 2", "Intermediate CP", "Binary search, backtracking, core containers, BFS/DFS, and intro DP."),
    LEVEL_3(3, "Level 3", "Advanced CP", "Shortest paths, DSU, MST, bitmask DP, LCA, Fenwick, and Segment trees."),
    LEVEL_4(4, "Level 4", "Expert CP", "DP optimizations, flows, SCC/bridges, KMP/Z/Trie/Hash, geometry, and combinatorics.");

    private final int order;
    private final String shortTitle;
    private final String title;
    private final String summary;

    CpLevel(int order, String shortTitle, String title, String summary) {
        this.order = order;
        this.shortTitle = shortTitle;
        this.title = title;
        this.summary = summary;
    }

    public int order() { return order; }
    public String shortTitle() { return shortTitle; }
    public String title() { return title; }
    public String summary() { return summary; }
    public String fullLabel() { return shortTitle + " — " + title; }
}
