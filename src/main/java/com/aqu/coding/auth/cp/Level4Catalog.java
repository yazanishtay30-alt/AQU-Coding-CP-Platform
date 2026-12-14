package com.aqu.coding.auth.cp;

import java.util.List;

/** Level 4 — Expert Competitive Programming (18 modules). */
final class Level4Catalog {
    private Level4Catalog() { }

    static List<CpTopic> topics() {
        return List.of(
            new CpTopic(
                "l4-advanced-dp", "4.1", "Advanced DP", CpLevel.LEVEL_4, "Expert",
                "Solve Sum-over-Subsets (SOS) DP, broken-profile tilings, expectation DP, and tree rerooting DP.",
                List.of("Sum over Subsets (SOS) DP in O(N · 2^N)", "Broken-profile / bitmask grid tiling DP", "Expectation and probability DP over DAGs and absorbing states", "Tree rerooting DP (computing answers for every root in O(N))"),
                List.of(
                    new CpResource("r-l4-adp-sos", "SOS DP (Sum over Subsets)", "USACO Guide", "https://usaco.guide/plat/dp-sos", ResourceType.GUIDE, "Expert", "l4-advanced-dp",
                        "Derives O(N · 2^N) subset aggregation without 3^N submask iteration."),
                    new CpResource("r-l4-adp-prof", "DP on Broken Profile", "USACO Guide", "https://usaco.guide/adv/dp-broken-profile", ResourceType.GUIDE, "Expert", "l4-advanced-dp",
                        "Teaches column-by-column profile masks for grid tiling and domino counts."),
                    new CpResource("r-l4-adp-roots", "All-Roots Tree DP", "USACO Guide", "https://usaco.guide/gold/all-roots", ResourceType.GUIDE, "Expert", "l4-advanced-dp",
                        "Shows how prefix/suffix child merges enable O(N) rerooting.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-adp-cses2181", "Counting Tilings", "CSES", "https://cses.fi/problemset/task/2181", "Hard", ""),
                    new CpPracticeProblem("p-l4-adp-cses1654", "SOS Bit Problem", "CSES", "https://cses.fi/problemset/task/1654", "Hard", ""),
                    new CpPracticeProblem("p-l4-adp-cf165e", "Compatible Numbers", "Codeforces", "https://codeforces.com/problemset/problem/165/E", "CF 2200", ""),
                    new CpPracticeProblem("p-l4-adp-atdps", "Digit Sum (AtCoder DP S)", "AtCoder", "https://atcoder.jp/contests/dp/tasks/dp_s", "Hard", "")
                ),
                4, List.of("l3-advanced-dp", "l3-bitmask-dp", "l3-tree-algorithms"),
                List.of("Apply SOS DP to count or optimize over subset/superset masks in O(N · 2^N)", "Build broken-profile transitions on small-width grids"),
                List.of("Writing loop orders incorrectly in SOS DP (bit dimension must be outer loop)", "Failing to invert/subtract properly in Rerooting DP when modulo division isn't safe (use prefix+suffix products instead)"),
                "Read USACO Guide Advanced DP techniques for alien trick and dynamic DP.", 0
            ),
            new CpTopic(
                "l4-dp-optimization", "4.2", "DP optimization", CpLevel.LEVEL_4, "Expert",
                "Cut quadratic O(N^2) DP transitions down to O(N log N) or O(N) via Convex Hull Trick, Divide & Conquer DP, and Slope Trick.",
                List.of("Convex Hull Trick (CHT) and Li Chao Tree for linear transition envelopes", "Divide & Conquer DP when optimal split point opt[i][j] is monotonic", "Knuth optimization for interval DP satisfying quadrangle inequality", "Slope Trick maintaining piecewise-linear convex DP functions via priority queues"),
                List.of(
                    new CpResource("r-l4-dpo-cht", "Convex Hull Trick and Li Chao Tree", "CP-Algorithms", "https://cp-algorithms.com/geometry/convex_hull_trick.html", ResourceType.ARTICLE, "Expert", "l4-dp-optimization",
                        "Covers monotonic deque CHT and arbitrary-slope Li Chao segment trees."),
                    new CpResource("r-l4-dpo-dnc", "Divide and Conquer DP", "CP-Algorithms", "https://cp-algorithms.com/dynamic_programming/divide-and-conquer-dp.html", ResourceType.ARTICLE, "Expert", "l4-dp-optimization",
                        "Explains O(K · N log N) optimization when opt(i, j) <= opt(i, j+1)."),
                    new CpResource("r-l4-dpo-slope", "Slope Trick", "USACO Guide", "https://usaco.guide/adv/slope-trick", ResourceType.GUIDE, "Expert", "l4-dp-optimization",
                        "Demonstrates priority-queue slope tracking for convex piecewise linear costs.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-dpo-cses2084", "Monster Game I", "CSES", "https://cses.fi/problemset/task/2084", "Hard", ""),
                    new CpPracticeProblem("p-l4-dpo-cf319c", "Kalila and Dimna in the Logging Industry", "Codeforces", "https://codeforces.com/problemset/problem/319/C", "CF 2100", ""),
                    new CpPracticeProblem("p-l4-dpo-cf321e", "Ciel and Gondolas", "Codeforces", "https://codeforces.com/problemset/problem/321/E", "CF 2600", ""),
                    new CpPracticeProblem("p-l4-dpo-atdpz", "Frog 3 (AtCoder DP Z)", "AtCoder", "https://atcoder.jp/contests/dp/tasks/dp_z", "Hard", "")
                ),
                4, List.of("l4-advanced-dp", "l3-segment-trees"),
                List.of("Verify monotonicity or quadrangle conditions before applying DP speedups", "Implement Li Chao Tree cleanly when slopes are not monotonic"),
                List.of("Cross-product overflow when comparing line intersections in CHT (use 128-bit integers or double tie-checks)", "Applying Divide & Conquer DP without checking opt monotonicity on small brute-force cases"),
                "Study Aliens Trick (WQS binary search) to remove the partition-count dimension K.", 1
            ),
            new CpTopic(
                "l4-graph-theory", "4.3", "Graph theory", CpLevel.LEVEL_4, "Expert",
                "Master Eulerian circuits/paths (Hierholzer's algorithm), 2-SAT implication graphs, and structural graph theorems.",
                List.of("Eulerian paths & circuits degree parity conditions (undirected vs directed)", "Hierholzer's O(V + E) iterative edge-popping algorithm", "2-SAT modeling: clause (a OR b) -> (~a => b) and (~b => a)", "Hall's Marriage Theorem and planar graph Euler's formula (V - E + F = 2)"),
                List.of(
                    new CpResource("r-l4-gt-euler", "Eulerian Path (Hierholzer's Algorithm)", "CP-Algorithms", "https://cp-algorithms.com/graph/euler_path.html", ResourceType.ARTICLE, "Expert", "l4-graph-theory",
                        "Details degree checks and linear-time edge deletion stack traversal."),
                    new CpResource("r-l4-gt-2sat", "2-SAT", "CP-Algorithms", "https://cp-algorithms.com/graph/2SAT.html", ResourceType.ARTICLE, "Expert", "l4-graph-theory",
                        "Reduces 2-CNF boolean satisfiability to Strongly Connected Components."),
                    new CpResource("r-l4-gt-usaco", "Eulerian Tours", "USACO Guide", "https://usaco.guide/adv/eulerian-tours", ResourceType.GUIDE, "Expert", "l4-graph-theory",
                        "Walks through directed and undirected Eulerian tours and De Bruijn sequences.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-gt-cses1691", "Mail Delivery", "CSES", "https://cses.fi/problemset/task/1691", "Hard", ""),
                    new CpPracticeProblem("p-l4-gt-cses1693", "Teleporters Path", "CSES", "https://cses.fi/problemset/task/1693", "Hard", ""),
                    new CpPracticeProblem("p-l4-gt-cses1684", "Giant Pizza (2-SAT)", "CSES", "https://cses.fi/problemset/task/1684", "Hard", "")
                ),
                3, List.of("l3-advanced-graphs", "l3-toposort"),
                List.of("Implement Hierholzer's algorithm cleanly in O(V + E) avoiding O(E^2) list scanning", "Translate boolean constraints into 2-SAT implication graphs"),
                List.of("Forgetting to verify that all non-isolated edges belong to a single connected component before printing an Euler tour", "Using linear scan instead of an edge pointer / used-edge array in Hierholzer's algorithm"),
                "Explore De Bruijn sequences via directed Eulerian cycles.", 2
            ),
            new CpTopic(
                "l4-scc", "4.4", "Strongly connected components", CpLevel.LEVEL_4, "Expert",
                "Partition directed graphs into mutually reachable components and condense them into a DAG in O(V + E).",
                List.of("Kosaraju's two-pass DFS vs Tarjan's single-pass low-link algorithm", "Condensation graph (DAG of SCCs) construction without duplicate edges", "2-SAT solution extraction via reverse topological order of SCC IDs", "Reachability and full-graph connectivity checks"),
                List.of(
                    new CpResource("r-l4-scc-cp", "Strongly Connected Components & Condensation", "CP-Algorithms", "https://cp-algorithms.com/graph/strongly-connected-components.html", ResourceType.ARTICLE, "Expert", "l4-scc",
                        "Explains Kosaraju's algorithm, Tarjan's variant, and building the condensed DAG."),
                    new CpResource("r-l4-scc-2sat", "2-SAT via SCC", "CP-Algorithms", "https://cp-algorithms.com/graph/2SAT.html", ResourceType.ARTICLE, "Expert", "l4-scc",
                        "Shows how Tarjan/Kosaraju component ordering yields valid 2-SAT assignments.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-scc-cses1682", "Flight Routes Check", "CSES", "https://cses.fi/problemset/task/1682", "Medium", ""),
                    new CpPracticeProblem("p-l4-scc-cses1683", "Planets and Kingdoms", "CSES", "https://cses.fi/problemset/task/1683", "Medium", ""),
                    new CpPracticeProblem("p-l4-scc-cses1686", "Coin Collector", "CSES", "https://cses.fi/problemset/task/1686", "Hard", "")
                ),
                3, List.of("l3-toposort"),
                List.of("Implement Kosaraju or Tarjan SCC in O(V + E) and run DP over the condensed DAG", "Check reachability across entire directed graphs cleanly"),
                List.of("Including vertices on a different DFS branch in Tarjan's low-link update instead of checking onStack[v]", "Running DP on the original graph instead of the condensed DAG"),
                "Combine SCC condensation with greedy or flow to make a directed graph strongly connected.", 3
            ),
            new CpTopic(
                "l4-bridges-articulation", "4.5", "Bridges and articulation points", CpLevel.LEVEL_4, "Expert",
                "Identify critical edges (bridges) and vertices (cut points) using DFS discovery time and low-link values in O(V + E).",
                List.of("tin[u] discovery time and low[u] earliest reachable ancestor via at most one back-edge", "Bridge condition: low[v] > tin[u]", "Articulation point condition: low[v] >= tin[u] (plus special root child-count >= 2 rule)", "Biconnected components and Bridge Tree compression"),
                List.of(
                    new CpResource("r-l4-ba-br", "Finding Bridges in O(N + M)", "CP-Algorithms", "https://cp-algorithms.com/graph/bridge-searching.html", ResourceType.ARTICLE, "Expert", "l4-bridges-articulation",
                        "Derives low-link recurrence and handles parallel edges cleanly."),
                    new CpResource("r-l4-ba-cut", "Finding Articulation Points", "CP-Algorithms", "https://cp-algorithms.com/graph/cutpoints.html", ResourceType.ARTICLE, "Expert", "l4-bridges-articulation",
                        "Details root vs non-root cut-vertex rules and duplicate-output prevention.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-ba-cses2076", "Necessary Roads", "CSES", "https://cses.fi/problemset/task/2076", "Hard", ""),
                    new CpPracticeProblem("p-l4-ba-cses2077", "Necessary Cities", "CSES", "https://cses.fi/problemset/task/2077", "Hard", ""),
                    new CpPracticeProblem("p-l4-ba-cf191c", "Fools and Roads (LCA / Tree Bridges)", "Codeforces", "https://codeforces.com/problemset/problem/191/C", "CF 1900", "")
                ),
                3, List.of("l3-advanced-graphs"),
                List.of("Find all bridges and articulation points in O(V + E) including multi-edge graphs", "Compress 2-edge-connected components into a bridge tree"),
                List.of("Using parent vertex ID instead of parent edge ID in bridge finding—parallel edges are NOT bridges!", "Reporting the same articulation point multiple times when multiple children satisfy low[v] >= tin[u]"),
                "Study Block-Cut Trees for vertex-biconnected path queries.", 0
            ),
            new CpTopic(
                "l4-network-flow", "4.6", "Network flow", CpLevel.LEVEL_4, "Expert",
                "Model capacity-constrained routing, min-cut duality, and vertex-splitting constraints using Dinic's Max Flow algorithm.",
                List.of("Residual graphs and augmenting paths", "Max-Flow Min-Cut Theorem (extracting min-cut edges from reachable set in residual graph)", "Dinic's algorithm: level graph BFS + blocking flow DFS with current-arc pointer", "Vertex capacities via in-node -> out-node splitting and multi-source/sink super-nodes"),
                List.of(
                    new CpResource("r-l4-nf-dinic", "Maximum Flow — Dinic's Algorithm", "CP-Algorithms", "https://cp-algorithms.com/graph/dinic.html", ResourceType.ARTICLE, "Expert", "l4-network-flow",
                        "Explains level graphs, blocking flows, and O(V^2 E) / O(E sqrt(V)) unit-network bounds."),
                    new CpResource("r-l4-nf-usaco", "Maximum Flow", "USACO Guide", "https://usaco.guide/adv/max-flow", ResourceType.GUIDE, "Expert", "l4-network-flow",
                        "Walks through flow network modeling, Dinic's, and scaling optimizations."),
                    new CpResource("r-l4-nf-cut", "Minimum Cut", "USACO Guide", "https://usaco.guide/adv/min-cut", ResourceType.GUIDE, "Expert", "l4-network-flow",
                        "Covers Project Selection, image segmentation, and reconstructing cut edges.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-nf-cses1694", "Download Speed", "CSES", "https://cses.fi/problemset/task/1694", "Hard", ""),
                    new CpPracticeProblem("p-l4-nf-cses1695", "Police Chase", "CSES", "https://cses.fi/problemset/task/1695", "Hard", ""),
                    new CpPracticeProblem("p-l4-nf-cses1711", "Distinct Routes", "CSES", "https://cses.fi/problemset/task/1711", "Hard", ""),
                    new CpPracticeProblem("p-l4-nf-kat", "Maximum Flow", "Kattis", "https://open.kattis.com/problems/maxflow", "Hard", "")
                ),
                4, List.of("l4-graph-theory", "l2-bfs"),
                List.of("Implement Dinic's algorithm cleanly with current-arc ptr[] optimization", "Recognize when optimization problems reduce to Max-Flow or Min-Cut (Closure Problem)"),
                List.of("Omitting current-arc ptr[] optimization in Dinic's DFS, causing TLE on large layered graphs", "Adding undirected edges as zero reverse capacity instead of bidirectional residual capacities"),
                "Study Push-Relabel and Flows with Lower Bounds / Demands.", 1
            ),
            new CpTopic(
                "l4-matching", "4.7", "Matching", CpLevel.LEVEL_4, "Expert",
                "Find maximum bipartite matchings, minimum vertex covers (Konig's theorem), and minimum-cost assignments.",
                List.of("Kuhn's O(V · E) DFS augmenting path algorithm vs Hopcroft-Karp / Dinic O(E sqrt(V))", "Konig's Theorem: Max Bipartite Matching = Min Vertex Cover, Max Independent Set = V - Matching", "Minimum Path Cover in a DAG via bipartite splitting", "Min-Cost Max-Flow (MCMF) and Hungarian Algorithm for weighted assignment"),
                List.of(
                    new CpResource("r-l4-mat-kuhn", "Kuhn's Algorithm for Maximum Bipartite Matching", "CP-Algorithms", "https://cp-algorithms.com/graph/kuhn_maximum_bipartite_matching.html", ResourceType.ARTICLE, "Expert", "l4-matching",
                        "Clean, concise augmenting-path implementation with greedy warm-start."),
                    new CpResource("r-l4-mat-hung", "Hungarian Algorithm", "CP-Algorithms", "https://cp-algorithms.com/graph/hungarian-algorithm.html", ResourceType.ARTICLE, "Expert", "l4-matching",
                        "Solves dense O(N^3) minimum-cost bipartite assignment."),
                    new CpResource("r-l4-mat-mcmf", "Minimum Cost Flow", "USACO Guide", "https://usaco.guide/adv/min-cost-flow", ResourceType.GUIDE, "Expert", "l4-matching",
                        "Covers SPFA/Dijkstra-with-potentials MCMF and assignment applications.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-mat-cses1696", "School Dance", "CSES", "https://cses.fi/problemset/task/1696", "Medium", ""),
                    new CpPracticeProblem("p-l4-mat-cses1709", "Coin Grid", "CSES", "https://cses.fi/problemset/task/1709", "Hard", ""),
                    new CpPracticeProblem("p-l4-mat-cses2129", "Task Assignment", "CSES", "https://cses.fi/problemset/task/2129", "Hard", "")
                ),
                3, List.of("l4-network-flow"),
                List.of("Reduce grid cover and DAG path cover tasks to bipartite matching", "Apply Dinic's O(E sqrt(V)) or Hungarian O(N^3) based on problem weights and density"),
                List.of("Using Kuhn's algorithm without a greedy initial matching or on N = 10^5 where Dinic/Hopcroft-Karp is needed", "Using Dijkstra in MCMF without Johnson vertex potentials after negative residual edges appear"),
                "Explore Blossom Algorithm for general non-bipartite graph matching.", 2
            ),
            new CpTopic(
                "l4-advanced-strings", "4.8", "Advanced string algorithms", CpLevel.LEVEL_4, "Expert",
                "Analyze patterns, palindromes, and substring structures in O(N) or O(N log N) using Manacher's, Suffix Arrays, and LCPs.",
                List.of("Manacher's algorithm for all palindromic radii in O(N)", "Suffix Array construction in O(N log N) and Kasai's O(N) LCP array", "Counting distinct substrings via N*(N+1)/2 - sum(LCP)", "Comparing KMP, Z, Trie, Aho-Corasick, and Rolling Hash tradeoffs"),
                List.of(
                    new CpResource("r-l4-astr-man", "Manacher's Algorithm", "CP-Algorithms", "https://cp-algorithms.com/string/manacher.html", ResourceType.ARTICLE, "Expert", "l4-advanced-strings",
                        "Computes all odd and even palindrome substrings in linear O(N) time."),
                    new CpResource("r-l4-astr-sa", "Suffix Array", "CP-Algorithms", "https://cp-algorithms.com/string/suffix-array.html", ResourceType.ARTICLE, "Expert", "l4-advanced-strings",
                        "Details cyclic-shift doubling sort and Kasai's LCP array."),
                    new CpResource("r-l4-astr-usaco", "String Searching Overview", "USACO Guide", "https://usaco.guide/adv/string-search", ResourceType.GUIDE, "Expert", "l4-advanced-strings",
                        "Surveys linear pattern matching tools and suffix structures.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-astr-cses1111", "Longest Palindrome", "CSES", "https://cses.fi/problemset/task/1111", "Medium", ""),
                    new CpPracticeProblem("p-l4-astr-cses2105", "Distinct Substrings", "CSES", "https://cses.fi/problemset/task/2105", "Hard", ""),
                    new CpPracticeProblem("p-l4-astr-cses2106", "Repeating Substring", "CSES", "https://cses.fi/problemset/task/2106", "Hard", "")
                ),
                3, List.of("l1-arrays-strings", "l2-sets-maps"),
                List.of("Pick the right linear string algorithm for pattern matching, borders, palindromes, or distinct substrings", "Use Suffix Array + LCP to solve lexicographical K-th substring queries"),
                List.of("Forgetting the sentinel '$' character smaller than all alphabet letters in Suffix Array construction", "Off-by-one errors converting between odd/even '#' sentinel indices in Manacher"),
                "Study Suffix Automaton (SAM) for O(N) substring state machines.", 3
            ),
            new CpTopic(
                "l4-kmp", "4.9", "KMP", CpLevel.LEVEL_4, "Expert",
                "Compute the Prefix Function pi[i] in O(N) for exact pattern matching, border chains, and string automaton transitions.",
                List.of("Prefix function pi[i]: longest proper prefix of s[0..i] that is also a suffix", "Amortized O(N) computation using fallback jumps j = pi[j - 1]", "Pattern matching via pattern + '#' + text", "KMP DP automaton (aut[i][c]) for counting strings avoiding forbidden substrings"),
                List.of(
                    new CpResource("r-l4-kmp-cp", "Prefix Function & Knuth-Morris-Pratt", "CP-Algorithms", "https://cp-algorithms.com/string/prefix-function.html", ResourceType.ARTICLE, "Expert", "l4-kmp",
                        "Derives the O(N) prefix function, border periods, and KMP automaton."),
                    new CpResource("r-l4-kmp-usaco", "String Searching (KMP & Z)", "USACO Guide", "https://usaco.guide/adv/string-search", ResourceType.GUIDE, "Expert", "l4-kmp",
                        "Covers KMP pattern matching and border analysis.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-kmp-cses1753", "String Matching", "CSES", "https://cses.fi/problemset/task/1753", "Medium", ""),
                    new CpPracticeProblem("p-l4-kmp-cses1732", "Finding Borders", "CSES", "https://cses.fi/problemset/task/1732", "Medium", ""),
                    new CpPracticeProblem("p-l4-kmp-cf471d", "MUH and Cube Walls", "Codeforces", "https://codeforces.com/problemset/problem/471/D", "CF 1800", "")
                ),
                3, List.of("l4-advanced-strings"),
                List.of("Compute pi[] in O(N) and walk the border chain pi[n-1], pi[pi[n-1]-1], ...", "Combine KMP with DP using the O(N · |Sigma|) prefix-function automaton"),
                List.of("Using a separator character in pattern + sep + text that actually appears in the input", "Forgetting that smallest period n - pi[n-1] only divides n cleanly when n % (n - pi[n-1]) == 0"),
                "Combine KMP with Aho-Corasick for multi-pattern simultaneous matching.", 0
            ),
            new CpTopic(
                "l4-z-algorithm", "4.10", "Z algorithm", CpLevel.LEVEL_4, "Expert",
                "Compute Z[i]—the LCP between s and suffix s[i..]—in O(N) using a sliding rightmost Z-box [l, r].",
                List.of("Z-array definition (Z[0] = 0, Z[i] = LCP(s, s[i..n-1]))", "Reusing previously matched intervals via [l, r] window", "Pattern matching and period detection using Z-values", "Direct equivalence and conversion between Z-function and KMP prefix function"),
                List.of(
                    new CpResource("r-l4-z-cp", "Z-function and its calculation", "CP-Algorithms", "https://cp-algorithms.com/string/z-function.html", ResourceType.ARTICLE, "Expert", "l4-z-algorithm",
                        "Explains the [l, r] Z-box invariant, O(N) proof, and period/substring applications."),
                    new CpResource("r-l4-z-usaco", "String Searching (Z-Algorithm)", "USACO Guide", "https://usaco.guide/adv/string-search", ResourceType.GUIDE, "Expert", "l4-z-algorithm",
                        "Contrasts Z-algorithm and KMP with practical examples.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-z-cses1733", "Finding Periods", "CSES", "https://cses.fi/problemset/task/1733", "Medium", ""),
                    new CpPracticeProblem("p-l4-z-cses2107", "String Functions", "CSES", "https://cses.fi/problemset/task/2107", "Medium", ""),
                    new CpPracticeProblem("p-l4-z-cf126b", "Password", "Codeforces", "https://codeforces.com/problemset/problem/126/B", "CF 1700", ""),
                    new CpPracticeProblem("p-l4-z-cf432d", "Prefixes and Suffixes", "Codeforces", "https://codeforces.com/problemset/problem/432/D", "CF 2000", "")
                ),
                4, List.of("l4-advanced-strings"),
                List.of("Implement the 12-line Z-function in O(N) and find all string periods", "Solve prefix-suffix occurrence counting problems cleanly"),
                List.of("Forgetting to check i + z[i] == n for suffix-prefix borders", "Setting Z[0] = n vs 0 inconsistently across problems"),
                "Study Main-Lorentz O(N log N) tandem repeats using Z-function.", 1
            ),
            new CpTopic(
                "l4-trie", "4.11", "Trie", CpLevel.LEVEL_4, "Expert",
                "Index dictionaries of strings or 30-bit integers as prefix trees for O(|S|) word DP, max-XOR queries, and Aho-Corasick multi-matching.",
                List.of("Character trie nodes (array[26] / map) for dictionary word-break DP", "Binary bit-trie (MSB -> LSB) for finding max(X ^ A[i]) in O(30) per query", "Reference counting in nodes to support deletion from binary trie", "Aho-Corasick automaton: Trie + KMP failure links for multi-pattern search"),
                List.of(
                    new CpResource("r-l4-tr-aho", "Aho-Corasick Algorithm", "CP-Algorithms", "https://cp-algorithms.com/string/aho_corasick.html", ResourceType.ARTICLE, "Expert", "l4-trie",
                        "Extends prefix tries with failure links for simultaneous multi-pattern dictionary matching."),
                    new CpResource("r-l4-tr-usaco", "String Searching & Tries", "USACO Guide", "https://usaco.guide/adv/string-search", ResourceType.GUIDE, "Expert", "l4-trie",
                        "Covers dictionary tries, word combinations DP, and Aho-Corasick.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-trie-cses1731", "Word Combinations", "CSES", "https://cses.fi/problemset/task/1731", "Hard", ""),
                    new CpPracticeProblem("p-l4-trie-cses1655", "Maximum Xor Subarray", "CSES", "https://cses.fi/problemset/task/1655", "Hard", ""),
                    new CpPracticeProblem("p-l4-trie-cf706d", "Vasiliy's Multiset", "Codeforces", "https://codeforces.com/problemset/problem/706/D", "CF 1800", ""),
                    new CpPracticeProblem("p-l4-trie-cf282e", "Sausage Maximization", "Codeforces", "https://codeforces.com/problemset/problem/282/E", "CF 2200", "")
                ),
                4, List.of("l4-advanced-strings", "l3-bit-manipulation"),
                List.of("Build flat array-backed tries (avoiding GC object overhead in Java/C++)", "Solve dynamic maximum-XOR queries with a binary trie in O(log(maxVal))"),
                List.of("Allocating 26-element Java/C++ heap objects per character when total characters exceed 10^6 (use flat int[MAX_NODES][26] arrays)", "Inserting binary trie bits LSB-first instead of MSB-first, breaking greedy max-XOR selection"),
                "Study Persistent Binary Tries for range max-XOR queries [l, r].", 2
            ),
            new CpTopic(
                "l4-rolling-hash", "4.12", "Rolling hash", CpLevel.LEVEL_4, "Expert",
                "Compare arbitrary substrings in O(1) after O(N) prefix hash precomputation using double polynomial hashes.",
                List.of("Polynomial rolling hash: H(s) = sum(s[i] * B^i) mod M", "O(1) substring hash extraction with precomputed powers (or prefix*p^k normalization)", "Double hashing (two independent large primes / random base) to beat birthday-paradox hacks", "Binary search + Hashing for O(log N) LCP and lexicographical string comparison"),
                List.of(
                    new CpResource("r-l4-rh-cp", "String Hashing", "CP-Algorithms", "https://cp-algorithms.com/string/string-hashing.html", ResourceType.ARTICLE, "Expert", "l4-rolling-hash",
                        "Explains collision probability, double hashing, and O(1) substring comparison."),
                    new CpResource("r-l4-rh-usaco", "String Hashing", "USACO Guide", "https://usaco.guide/gold/hashing", ResourceType.GUIDE, "Expert", "l4-rolling-hash",
                        "Shows randomized base selection and fast O(log N) LCP binary search.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-rh-cses1753", "String Matching", "CSES", "https://cses.fi/problemset/task/1753", "Medium", ""),
                    new CpPracticeProblem("p-l4-rh-cf514c", "Watto and Mechanism", "Codeforces", "https://codeforces.com/problemset/problem/514/C", "CF 2000", ""),
                    new CpPracticeProblem("p-l4-rh-cf1200e", "Compress Words", "Codeforces", "https://codeforces.com/problemset/problem/1200/E", "CF 2000", "")
                ),
                3, List.of("l4-advanced-strings", "l4-modular-arithmetic"),
                List.of("Implement double-modulus randomized rolling hash resistant to anti-hash tests", "Combine hashing + binary search to compare arbitrary substrings lexicographically"),
                List.of("Using a single fixed base/mod (like 31 and 10^9+7) on Codeforces where Thue-Morse anti-hash tests cause collisions", "Mapping 'a' to 0 instead of 1 (leading 'a' and 'aa' collide!)"),
                "Explore XOR / polynomial multiset hashing for testing if two subarrays are permutations.", 3
            ),
            new CpTopic(
                "l4-number-theory", "4.13", "Number theory", CpLevel.LEVEL_4, "Expert",
                "Use Sieve of Eratosthenes, SPF factorization, Extended Euclidean algorithm, and Euler's Totient for multiplicative problems.",
                List.of("Sieve of Eratosthenes in O(N log log N) and Linear Sieve with Smallest Prime Factor (SPF)", "O(log N) prime factorization using precomputed SPF", "Extended Euclidean algorithm: ax + by = gcd(a, b) and linear Diophantine equations", "Euler's Totient phi(n) and Mobius/multiplicative properties"),
                List.of(
                    new CpResource("r-l4-nt-sieve", "Sieve of Eratosthenes", "CP-Algorithms", "https://cp-algorithms.com/algebra/sieve-of-eratosthenes.html", ResourceType.ARTICLE, "Expert", "l4-number-theory",
                        "Covers classic sieve, bitset optimization, and segmented sieve up to 10^12."),
                    new CpResource("r-l4-nt-ext", "Extended Euclidean Algorithm", "CP-Algorithms", "https://cp-algorithms.com/algebra/extended-euclid-algorithm.html", ResourceType.ARTICLE, "Expert", "l4-number-theory",
                        "Derives integer Bezout coefficients for general modular inverses and Diophantine equations."),
                    new CpResource("r-l4-nt-usaco", "Divisibility", "USACO Guide", "https://usaco.guide/gold/divisibility", ResourceType.GUIDE, "Expert", "l4-number-theory",
                        "Teaches SPF factorization, totient function, and divisor counting.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-nt-cses1713", "Counting Divisors", "CSES", "https://cses.fi/problemset/task/1713", "Easy", ""),
                    new CpPracticeProblem("p-l4-nt-cses1081", "Common Divisors", "CSES", "https://cses.fi/problemset/task/1081", "Medium", ""),
                    new CpPracticeProblem("p-l4-nt-cses2417", "Counting Coprime Pairs", "CSES", "https://cses.fi/problemset/task/2417", "Hard", "")
                ),
                4, List.of("l1-basic-math"),
                List.of("Factor millions of integers per second using precomputed SPF tables", "Solve linear Diophantine equations and count coprime pairs via inclusion-exclusion / Mobius"),
                List.of("Starting sieve inner loop at 2*i instead of i*i (remember i * i overflows 32-bit int when i > 46340!)", "Assuming N <= 10^9 fits in a single-pass sieve (use segmented sieve or Pollard's rho)"),
                "Study Pollard's Rho and Miller-Rabin for 64-bit primality & factorization.", 0
            ),
            new CpTopic(
                "l4-modular-arithmetic", "4.14", "Modular arithmetic", CpLevel.LEVEL_4, "Expert",
                "Perform exact exponentiation, division via modular inverses, and Chinese Remainder Theorem (CRT) reductions safely.",
                List.of("Modular addition/subtraction ((a - b) % M + M) % M and 64-bit multiplication", "Binary exponentiation (a^b mod M) in O(log b)", "Modular inverse via Fermat's Little Theorem a^(p-2) mod p (prime p) or Extended Euclid", "Chinese Remainder Theorem (CRT) and Garner's algorithm"),
                List.of(
                    new CpResource("r-l4-mod-exp", "Binary Exponentiation", "CP-Algorithms", "https://cp-algorithms.com/algebra/binary-exp.html", ResourceType.ARTICLE, "Expert", "l4-modular-arithmetic",
                        "Covers O(log N) modular power, matrix exponentiation, and overflow-free multiplication."),
                    new CpResource("r-l4-mod-inv", "Modular Multiplicative Inverse", "CP-Algorithms", "https://cp-algorithms.com/algebra/module-inverse.html", ResourceType.ARTICLE, "Expert", "l4-modular-arithmetic",
                        "Shows Fermat's Little Theorem, Extended Euclid, and O(N) linear inverse precomputation."),
                    new CpResource("r-l4-mod-usaco", "Modular Arithmetic", "USACO Guide", "https://usaco.guide/gold/modular", ResourceType.GUIDE, "Expert", "l4-modular-arithmetic",
                        "Explains mod operations, Fermat exponentiation traps (a^(b^c) mod p uses mod p-1!), and inverses.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-mod-cses1095", "Exponentiation", "CSES", "https://cses.fi/problemset/task/1095", "Easy", ""),
                    new CpPracticeProblem("p-l4-mod-cses1712", "Exponentiation II", "CSES", "https://cses.fi/problemset/task/1712", "Medium", ""),
                    new CpPracticeProblem("p-l4-mod-cses1722", "Fibonacci Numbers (Matrix Expo)", "CSES", "https://cses.fi/problemset/task/1722", "Medium", "")
                ),
                3, List.of("l4-number-theory"),
                List.of("Compute modular powers and inverses cleanly without negative-remainder or overflow bugs", "Apply Fermat's theorem carefully on stacked exponents a^(b^c) mod p"),
                List.of("Using Fermat's Little Theorem when the modulus is composite or when gcd(a, M) != 1", "Reducing the exponent modulo M instead of modulo M - 1 (or phi(M))!"),
                "Practice Matrix Exponentiation over modular rings for O(K^3 log N) linear recurrences.", 1
            ),
            new CpTopic(
                "l4-combinatorics", "4.15", "Combinatorics", CpLevel.LEVEL_4, "Expert",
                "Count discrete configurations with precomputed factorials, Stars & Bars, Inclusion-Exclusion, Derangements, and Catalan numbers.",
                List.of("O(N) factorial and inverse-factorial precomputation for O(1) nCr mod p", "Stars and Bars (multiset combinations) and Pascal's identity for small/composite mods", "Principle of Inclusion-Exclusion (PIE) and Derangements", "Catalan numbers (1 / (n + 1)) * C(2n, n) for balanced parentheses and binary trees"),
                List.of(
                    new CpResource("r-l4-cmb-binom", "Binomial Coefficients", "CP-Algorithms", "https://cp-algorithms.com/combinatorics/binomial-coefficients.html", ResourceType.ARTICLE, "Expert", "l4-combinatorics",
                        "Covers O(1) factorial queries, Pascal's triangle, and Lucas' theorem."),
                    new CpResource("r-l4-cmb-ie", "The Inclusion-Exclusion Principle", "CP-Algorithms", "https://cp-algorithms.com/combinatorics/inclusion-exclusion.html", ResourceType.ARTICLE, "Expert", "l4-combinatorics",
                        "Shows PIE applications to derangements, coprime counts, and bounded sums."),
                    new CpResource("r-l4-cmb-usaco", "Combinatorics", "USACO Guide", "https://usaco.guide/gold/combo", ResourceType.GUIDE, "Expert", "l4-combinatorics",
                        "Demonstrates precomputed nCr, Stars & Bars, and modular counting.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-cmb-cses1079", "Binomial Coefficients", "CSES", "https://cses.fi/problemset/task/1079", "Easy", ""),
                    new CpPracticeProblem("p-l4-cmb-cses1715", "Creating Strings II", "CSES", "https://cses.fi/problemset/task/1715", "Easy", ""),
                    new CpPracticeProblem("p-l4-cmb-cses1716", "Distributing Apples", "CSES", "https://cses.fi/problemset/task/1716", "Medium", ""),
                    new CpPracticeProblem("p-l4-cmb-cses2064", "Bracket Sequences I", "CSES", "https://cses.fi/problemset/task/2064", "Medium", "")
                ),
                4, List.of("l4-modular-arithmetic", "l2-basic-dp"),
                List.of("Precompute fact[] and invFact[] in O(N + log M) to answer millions of nCr queries", "Apply Inclusion-Exclusion and Stars & Bars cleanly to constrained distributions"),
                List.of("Computing invFact[i] by calling binary power N times (O(N log M)) instead of computing invFact[N] once and multiplying down in O(N)", "Forgetting edge case k < 0 or k > n returning 0 in nCr(n, k)"),
                "Learn Burnside's Lemma for counting distinct objects under rotational symmetries.", 2
            ),
            new CpTopic(
                "l4-geometry", "4.16", "Computational geometry", CpLevel.LEVEL_4, "Expert",
                "Use integer vector cross/dot products, orientation tests, shoelace polygon areas, and Graham/Andrew Convex Hull without floating-point drift.",
                List.of("2D Point/Vector struct with exact 64-bit integer dot and cross products", "CCW orientation test (left turn / collinear / right turn)", "Segment-segment intersection and Point-in-Polygon (ray casting / binary search for convex)", "Shoelace formula (2 * Area), Pick's Theorem, and Andrew's Monotone Chain Convex Hull"),
                List.of(
                    new CpResource("r-l4-geo-basic", "Basic Geometry", "CP-Algorithms", "https://cp-algorithms.com/geometry/basic-geometry.html", ResourceType.ARTICLE, "Expert", "l4-geometry",
                        "Covers exact vector dot/cross products, projections, and line intersections."),
                    new CpResource("r-l4-geo-hull", "Convex Hull (Graham / Andrew's Monotone Chain)", "CP-Algorithms", "https://cp-algorithms.com/geometry/convex-hull.html", ResourceType.ARTICLE, "Expert", "l4-geometry",
                        "Implements O(N log N) upper/lower hull construction without floating-point atan2."),
                    new CpResource("r-l4-geo-usaco", "Geometry Primitives", "USACO Guide", "https://usaco.guide/plat/geo-pri", ResourceType.GUIDE, "Expert", "l4-geometry",
                        "Teaches integer orientation tests, sweep-line segment intersection, and polygon area.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-geo-cses2189", "Point Location Test", "CSES", "https://cses.fi/problemset/task/2189", "Easy", ""),
                    new CpPracticeProblem("p-l4-geo-cses2190", "Line Segment Intersection", "CSES", "https://cses.fi/problemset/task/2190", "Medium", ""),
                    new CpPracticeProblem("p-l4-geo-cses2191", "Polygon Area", "CSES", "https://cses.fi/problemset/task/2191", "Easy", ""),
                    new CpPracticeProblem("p-l4-geo-cses2195", "Convex Hull", "CSES", "https://cses.fi/problemset/task/2195", "Medium", "")
                ),
                4, List.of("l1-sorting", "l1-basic-math"),
                List.of("Keep all coordinates and cross products in exact integer arithmetic (avoiding slopes/atan2)", "Build Convex Hulls and test segment intersections including collinear overlap cases"),
                List.of("Using slope division dy / dx (breaks on vertical lines and suffers from floating-point inaccuracy)", "Overflowing 64-bit long when multiplying coordinates up to 10^9 without shifting to an origin or using BigInteger/128-bit"),
                "Study Rotating Calipers, Half-plane Intersection, and Closest Pair of Points.", 3
            ),
            new CpTopic(
                "l4-advanced-ds", "4.17", "Advanced data structures", CpLevel.LEVEL_4, "Expert",
                "Scale range and tree queries to dynamic versions, path modifications, and sub-tree decomposition via HLD, Centroid Decomposition, Persistent Segment Trees, and Treaps.",
                List.of("Heavy-Light Decomposition (HLD) decomposing tree paths into O(log N) contiguous segments", "Centroid Decomposition for distance-count queries on trees in O(N log N)", "Persistent Segment Trees (path-copying immutable versions for K-th number in [l, r])", "Implicit Treap / Rope for array cut-and-paste / reversal queries in O(log N)"),
                List.of(
                    new CpResource("r-l4-ads-hld", "Heavy-Light Decomposition", "CP-Algorithms", "https://cp-algorithms.com/graph/hld.html", ResourceType.ARTICLE, "Expert", "l4-advanced-ds",
                        "Explains heavy-edge ordering so every root-to-node path touches O(log N) chains."),
                    new CpResource("r-l4-ads-cent", "Centroid Decomposition", "CP-Algorithms", "https://cp-algorithms.com/graph/centroid_decomposition.html", ResourceType.ARTICLE, "Expert", "l4-advanced-ds",
                        "Builds an O(log N)-depth centroid tree for path-length queries."),
                    new CpResource("r-l4-ads-pers", "Persistent Data Structures", "USACO Guide", "https://usaco.guide/adv/persistent", ResourceType.GUIDE, "Expert", "l4-advanced-ds",
                        "Covers persistent arrays and persistent segment trees for historical queries."),
                    new CpResource("r-l4-ads-treap", "Treap (Cartesian Tree)", "CP-Algorithms", "https://cp-algorithms.com/data_structures/treap.html", ResourceType.ARTICLE, "Expert", "l4-advanced-ds",
                        "Implements split/merge implicit treaps with lazy reversal tags.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-ads-cses2134", "Path Queries II", "CSES", "https://cses.fi/problemset/task/2134", "Hard", ""),
                    new CpPracticeProblem("p-l4-ads-cses1737", "Range Queries and Copies", "CSES", "https://cses.fi/problemset/task/1737", "Hard", ""),
                    new CpPracticeProblem("p-l4-ads-cses2072", "Cut and Paste", "CSES", "https://cses.fi/problemset/task/2072", "Hard", ""),
                    new CpPracticeProblem("p-l4-ads-cf342e", "Xenia and Tree", "Codeforces", "https://codeforces.com/problemset/problem/342/E", "CF 2400", "")
                ),
                4, List.of("l3-segment-trees", "l3-lca"),
                List.of("Combine HLD + Segment Tree to support arbitrary tree path updates and queries", "Apply Centroid Decomposition to count or minimize path distances dynamically"),
                List.of("Putting heavy child AFTER light children in HLD DFS, destroying contiguous chain numbering", "Forgetting to propagate lazy reversal tags before accessing treap children"),
                "Study Link-Cut Trees and Segment Tree Beats.", 0
            ),
            new CpTopic(
                "l4-icpc-techniques", "4.18", "Advanced techniques used in Codeforces/ICPC competitions", CpLevel.LEVEL_4, "Expert",
                "Synthesize contest-winning ICPC/Codeforces Grandmaster tools: FFT/NTT polynomial convolution, Sprague-Grundy game theory, Meet-in-the-Middle, and Matrix Exponentiation.",
                List.of("Fast Fourier Transform (FFT) / NTT for O(N log N) polynomial multiplication & convolution", "Sprague-Grundy Theorem and Nimber XOR sums for impartial combinatorial games", "Meet-in-the-Middle splitting N = 40 into two 2^20 halves", "CDQ Divide & Conquer, Offline Dynamic Connectivity, and Interactive query strategies"),
                List.of(
                    new CpResource("r-l4-icpc-fft", "Fast Fourier Transform (FFT / NTT)", "CP-Algorithms", "https://cp-algorithms.com/algebra/fft.html", ResourceType.ARTICLE, "Expert", "l4-icpc-techniques",
                        "Covers Cooley-Tukey iterative FFT, complex roots of unity, and Number Theoretic Transform."),
                    new CpResource("r-l4-icpc-nim", "Sprague-Grundy Theorem. Nim", "CP-Algorithms", "https://cp-algorithms.com/game_theory/sprague-grundy-nim.html", ResourceType.ARTICLE, "Expert", "l4-icpc-techniques",
                        "Proves Grundy value equivalence between arbitrary impartial games and Nim piles."),
                    new CpResource("r-l4-icpc-mitm", "Meet in the Middle", "USACO Guide", "https://usaco.guide/gold/meet-in-the-middle", ResourceType.GUIDE, "Expert", "l4-icpc-techniques",
                        "Turns O(2^N) into O(2^(N/2)) via split-and-merge lookup."),
                    new CpResource("r-l4-icpc-del", "Offline Deletion & Dynamic Connectivity", "USACO Guide", "https://usaco.guide/adv/offline-del", ResourceType.GUIDE, "Expert", "l4-icpc-techniques",
                        "Combines Segment Tree over time intervals with Rollback DSU.")
                ),
                List.of(
                    new CpPracticeProblem("p-l4-icpc-cses1628", "Meet in the Middle", "CSES", "https://cses.fi/problemset/task/1628", "Medium", ""),
                    new CpPracticeProblem("p-l4-icpc-cses2111", "Apples and Bananas (FFT)", "CSES", "https://cses.fi/problemset/task/2111", "Hard", ""),
                    new CpPracticeProblem("p-l4-icpc-cses1730", "Nim Game I", "CSES", "https://cses.fi/problemset/task/1730", "Easy", ""),
                    new CpPracticeProblem("p-l4-icpc-cses2133", "Dynamic Connectivity", "CSES", "https://cses.fi/problemset/task/2133", "Hard", "")
                ),
                4, List.of("l4-dp-optimization", "l4-advanced-ds", "l4-network-flow", "l4-combinatorics"),
                List.of("Recognize convolution structure (c[k] = sum a[i]*b[k-i]) and apply FFT/NTT", "Compute Grundy values for composite games and use time-segment-tree + Rollback DSU"),
                List.of("Precision loss in double-based FFT when coefficients exceed 10^14 (split coefficients into 15-bit halves or use NTT mod 998244353)", "Forgetting to flush stdout after every interactive query in ICPC/Codeforces interactive tasks"),
                "Practice virtual ICPC regional sets and Codeforces Div. 1 rounds under 5-hour team conditions.", 1
            )
        );
    }
}
