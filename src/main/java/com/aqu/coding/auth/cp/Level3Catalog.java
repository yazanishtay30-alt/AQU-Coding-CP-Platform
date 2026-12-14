package com.aqu.coding.auth.cp;

import java.util.List;

/** Level 3 — Advanced Competitive Programming (17 modules). */
final class Level3Catalog {
    private Level3Catalog() { }

    static List<CpTopic> topics() {
        return List.of(
            new CpTopic(
                "l3-advanced-graphs", "3.1", "Advanced graph algorithms", CpLevel.LEVEL_3, "Advanced",
                "Solve layered state-space graphs, functional graph cycles, and multi-constraint network traversals.",
                List.of("State-expanded graphs (vertex, coupons/parity/mask)", "Functional graphs (outdegree = 1): rho tails + cycles", "Shortest-path DAG construction (keeping only tight edges)", "Grid-to-graph reductions with portals or costs"),
                List.of(
                    new CpResource("r-l3-ag-usaco", "Functional Graphs", "USACO Guide", "https://usaco.guide/silver/func-graphs", ResourceType.GUIDE, "Advanced", "l3-advanced-graphs",
                        "Covers successor graphs, cycle entry finding, and binary jumping on functional graphs."),
                    new CpResource("r-l3-ag-cses", "Shortest Paths & Advanced Graphs (CSES Ch. 13-16)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Advanced", "l3-advanced-graphs",
                        "Surveys successor graphs, shortest-path DAGs, and state-space modeling.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-ag-cses1195", "Flight Discount", "CSES", "https://cses.fi/problemset/task/1195", "Medium", ""),
                    new CpPracticeProblem("p-l3-ag-cses1202", "Investigation", "CSES", "https://cses.fi/problemset/task/1202", "Hard", ""),
                    new CpPracticeProblem("p-l3-ag-cses1751", "Planets Cycles", "CSES", "https://cses.fi/problemset/task/1751", "Medium", "")
                ),
                3, List.of("l2-connected-components", "l2-basic-shortest-paths"),
                List.of("Model extra problem states (e.g., coupon used or remainder mod K) as layered graph vertices", "Decompose functional graphs into trees rooted on directed cycles"),
                List.of("Mutating global edge weights instead of encoding state transitions cleanly in (node, state)", "Exceeding memory when multiplying V by too many auxiliary state dimensions"),
                "Combine shortest-path DAGs with DP to count shortest routes and bottlenecks.", 0
            ),
            new CpTopic(
                "l3-dijkstra", "3.2", "Dijkstra", CpLevel.LEVEL_3, "Advanced",
                "Compute single-source shortest paths in nonnegative weighted graphs in O((V + E) log V) using a min-heap.",
                List.of("Greedy finality of settled minimum-distance vertices", "Stale-entry discard check: if (d > dist[u]) continue;", "64-bit long distances (up to 10^18) when summing edge weights up to 10^9", "Why negative edge weights break Dijkstra's greedy invariant"),
                List.of(
                    new CpResource("r-l3-dij-cp", "Dijkstra on Sparse Graphs", "CP-Algorithms", "https://cp-algorithms.com/graph/dijkstra_sparse.html", ResourceType.ARTICLE, "Advanced", "l3-dijkstra",
                        "Presents the O(M log N) priority-queue implementation with stale-pair skipping."),
                    new CpResource("r-l3-dij-usaco", "Shortest Paths with Non-Negative Edge Weights", "USACO Guide", "https://usaco.guide/gold/shortest-paths", ResourceType.GUIDE, "Advanced", "l3-dijkstra",
                        "Walks through Dijkstra, state-space Dijkstra, and K-shortest routes.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-dij-cses1671", "Shortest Routes I", "CSES", "https://cses.fi/problemset/task/1671", "Medium", ""),
                    new CpPracticeProblem("p-l3-dij-cf20c", "Dijkstra?", "Codeforces", "https://codeforces.com/problemset/problem/20/C", "CF 1900", ""),
                    new CpPracticeProblem("p-l3-dij-kat", "Single source shortest path, non-negative weights", "Kattis", "https://open.kattis.com/problems/shortestpath1", "Medium", "")
                ),
                4, List.of("l2-basic-shortest-paths", "l2-heaps"),
                List.of("Implement O((V + E) log V) Dijkstra cleanly with 64-bit distances and path reconstruction", "Recognize dense vs sparse complexity tradeoffs"),
                List.of("Omitting the if (d != dist[u]) continue check, causing O(E^2) TLE on dense multi-edges", "Using 32-bit int when shortest path sums reach 10^14"),
                "Implement Dial's algorithm or K-shortest paths (CSES Flight Routes).", 1
            ),
            new CpTopic(
                "l3-bellman-ford", "3.3", "Bellman-Ford", CpLevel.LEVEL_3, "Advanced",
                "Handle negative edge weights and detect reachable negative-weight cycles in O(V · E) time.",
                List.of("N - 1 full edge-relaxation rounds guarantee shortest paths without negative cycles", "Nth round relaxation check to detect negative cycles", "Walking N parent pointers back from a relaxed vertex to reconstruct the cycle", "Difference constraints system modeling (x_v - x_u <= w)"),
                List.of(
                    new CpResource("r-l3-bf-cp", "Bellman-Ford Algorithm", "CP-Algorithms", "https://cp-algorithms.com/graph/bellman_ford.html", ResourceType.ARTICLE, "Advanced", "l3-bellman-ford",
                        "Covers negative edges, cycle detection, and SPFA caveats."),
                    new CpResource("r-l3-bf-neg", "Finding a Negative Cycle", "CP-Algorithms", "https://cp-algorithms.com/graph/finding-negative-cycle-in-graph.html", ResourceType.ARTICLE, "Advanced", "l3-bellman-ford",
                        "Shows how to backtrack N steps to land inside and extract the exact negative cycle."),
                    new CpResource("r-l3-bf-usaco", "Shortest Paths with Negative Edge Weights", "USACO Guide", "https://usaco.guide/adv/sp-neg", ResourceType.GUIDE, "Advanced", "l3-bellman-ford",
                        "Reviews Bellman-Ford and difference-constraint applications.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-bf-cses1673", "High Score", "CSES", "https://cses.fi/problemset/task/1673", "Medium", ""),
                    new CpPracticeProblem("p-l3-bf-cses1197", "Cycle Finding", "CSES", "https://cses.fi/problemset/task/1197", "Hard", "")
                ),
                3, List.of("l2-basic-shortest-paths"),
                List.of("Detect whether a negative cycle affects paths from source to target (not merely anywhere in the graph)", "Extract and output any negative cycle"),
                List.of("Relaxing INF + negative_weight from unreachable nodes without guarding dist[u] < INF", "Reporting a disconnected negative cycle that cannot reach the destination"),
                "Formulate systems of linear inequalities x_j - x_i <= c_k as shortest-path graphs.", 2
            ),
            new CpTopic(
                "l3-floyd-warshall", "3.4", "Floyd-Warshall", CpLevel.LEVEL_3, "Advanced",
                "Compute all-pairs shortest paths in O(V^3) with a 3-line DP over intermediate vertices k.",
                List.of("DP formulation: d[i][j] = min(d[i][j], d[i][k] + d[k][j])", "Crucial k-outermost loop order (intermediate vertex k must be outer loop!)", "Transitive closure and min-plus matrix intuition", "Negative cycle detection via d[i][i] < 0"),
                List.of(
                    new CpResource("r-l3-fw-cp", "Floyd-Warshall Algorithm", "CP-Algorithms", "https://cp-algorithms.com/graph/all-pair-shortest-path-floyd-warshall.html", ResourceType.ARTICLE, "Advanced", "l3-floyd-warshall",
                        "Derives the O(V^3) all-pairs DP and warns about negative-weight overflow."),
                    new CpResource("r-l3-fw-usaco", "All-Pairs Shortest Paths (Shortest Paths Guide)", "USACO Guide", "https://usaco.guide/gold/shortest-paths", ResourceType.GUIDE, "Advanced", "l3-floyd-warshall",
                        "Compares Floyd-Warshall for N <= 500 against repeated Dijkstra for sparse graphs.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-fw-cses1672", "Shortest Routes II", "CSES", "https://cses.fi/problemset/task/1672", "Medium", ""),
                    new CpPracticeProblem("p-l3-fw-cf295b", "Road Reparation & Incremental Floyd-Warshall", "CSES", "https://cses.fi/problemset/task/1675", "Medium", "")
                ),
                3, List.of("l2-basic-shortest-paths", "l2-basic-dp"),
                List.of("Write Floyd-Warshall cleanly when N <= 500 and handle parallel edges by taking min on input", "Incrementally add vertices by running a single k-iteration when vertices activate offline"),
                List.of("Putting k as the innermost loop instead of the outermost loop, breaking DP correctness", "Overwriting an undirected parallel edge input instead of taking Math.min(d[u][v], w)"),
                "Study transitive closure speedups via 64-bit bitsets (O(V^3 / 64)).", 3
            ),
            new CpTopic(
                "l3-dsu", "3.5", "DSU", CpLevel.LEVEL_3, "Advanced",
                "Merge disjoint sets and query connectivity in nearly O(1) amortized time using path compression and union by rank/size.",
                List.of("Parent array and size/rank tracking", "Path compression in find(x) and union by size/rank", "Maintaining component sizes, max component, and custom aggregates per root", "DSU with rollback (without path compression) for offline dynamic connectivity"),
                List.of(
                    new CpResource("r-l3-dsu-cp", "Disjoint Set Union (DSU)", "CP-Algorithms", "https://cp-algorithms.com/data_structures/disjoint_set_union.html", ResourceType.ARTICLE, "Advanced", "l3-dsu",
                        "Covers path compression, union by size/rank, bipartite DSU, and offline RMQ."),
                    new CpResource("r-l3-dsu-usaco", "Disjoint Set Union", "USACO Guide", "https://usaco.guide/gold/dsu", ResourceType.GUIDE, "Advanced", "l3-dsu",
                        "Shows clean DSU templates and applications to offline queries and trees."),
                    new CpResource("r-l3-dsu-edu", "Codeforces EDU: DSU", "Codeforces EDU", "https://codeforces.com/edu/courses", ResourceType.COURSE, "Advanced", "l3-dsu",
                        "Step-by-step practice sequence from basic union-find to parity DSU and rollbacks.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-dsu-cses1676", "Road Construction", "CSES", "https://cses.fi/problemset/task/1676", "Medium", ""),
                    new CpPracticeProblem("p-l3-dsu-cf25d", "Roads not only in Berland", "Codeforces", "https://codeforces.com/problemset/problem/25/D", "CF 1900", ""),
                    new CpPracticeProblem("p-l3-dsu-kat", "Union-Find", "Kattis", "https://open.kattis.com/problems/unionfind", "Medium", "")
                ),
                4, List.of("l2-connected-components"),
                List.of("Write a 20-line DSU supporting component count, size queries, and fast merging", "Process edge deletions offline in reverse using DSU"),
                List.of("Forgetting to check if (u == v) before adding size[v] into size[u], doubling component size", "Applying path compression in rollback DSU (which breaks O(log N) undo)"),
                "Study small-to-large merging (DSU on tree) and Kruskal Reconstruction Trees.", 0
            ),
            new CpTopic(
                "l3-mst", "3.6", "Minimum spanning trees", CpLevel.LEVEL_3, "Advanced",
                "Connect all vertices at minimum total edge weight using Kruskal's algorithm with DSU or Prim's priority-queue expansion.",
                List.of("Cut property and cycle property of spanning trees", "Kruskal's algorithm: sort edges by weight, accept if endpoints are in different DSU sets", "Prim's algorithm for dense graphs (O(V^2) without heap)", "Checking connectivity (exactly V - 1 accepted edges)"),
                List.of(
                    new CpResource("r-l3-mst-cp", "Minimum Spanning Tree — Kruskal with DSU", "CP-Algorithms", "https://cp-algorithms.com/graph/mst_kruskal_with_dsu.html", ResourceType.ARTICLE, "Advanced", "l3-mst",
                        "Implements O(M log N) Kruskal using Disjoint Set Union."),
                    new CpResource("r-l3-mst-usaco", "Minimum Spanning Trees", "USACO Guide", "https://usaco.guide/gold/mst", ResourceType.GUIDE, "Advanced", "l3-mst",
                        "Compares Kruskal's vs Prim's and explores bottleneck spanning trees.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-mst-cses1675", "Road Reparation", "CSES", "https://cses.fi/problemset/task/1675", "Medium", ""),
                    new CpPracticeProblem("p-l3-mst-cf609e", "Minimum spanning tree for each edge", "Codeforces", "https://codeforces.com/problemset/problem/609/E", "CF 2100", ""),
                    new CpPracticeProblem("p-l3-mst-kat", "Minimum Spanning Tree", "Kattis", "https://open.kattis.com/problems/minspantree", "Medium", "")
                ),
                3, List.of("l3-dsu", "l2-greedy"),
                List.of("Build an MST in O(M log M) and verify if the graph is disconnected", "Find bottleneck path weights using Kruskal + Binary Lifting"),
                List.of("Forgetting to verify edgeCount == N - 1 before declaring an MST exists", "Summing weights in 32-bit int instead of 64-bit long"),
                "Study Second-Best Minimum Spanning Tree and Manhattan MST.", 1
            ),
            new CpTopic(
                "l3-toposort", "3.7", "Topological sorting", CpLevel.LEVEL_3, "Advanced",
                "Order vertices of a Directed Acyclic Graph (DAG) so every directed edge u -> v comes before v, unlocking DAG DP.",
                List.of("Kahn's indegree-0 queue algorithm (detects cycles when processed < V)", "DFS post-order reversal topological sort", "Lexicographically smallest topological order using a min-heap", "Longest path and path-counting DP over topological order"),
                List.of(
                    new CpResource("r-l3-topo-cp", "Topological Sorting", "CP-Algorithms", "https://cp-algorithms.com/graph/topological-sort.html", ResourceType.ARTICLE, "Advanced", "l3-toposort",
                        "Derives DFS-based topological ordering and cycle checks."),
                    new CpResource("r-l3-topo-usaco", "Topological Sort", "USACO Guide", "https://usaco.guide/gold/toposort", ResourceType.GUIDE, "Advanced", "l3-toposort",
                        "Covers Kahn's algorithm, cycle detection, and DAG DP transitions.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-topo-cses1679", "Course Schedule", "CSES", "https://cses.fi/problemset/task/1679", "Medium", ""),
                    new CpPracticeProblem("p-l3-topo-cses1680", "Longest Flight Route", "CSES", "https://cses.fi/problemset/task/1680", "Medium", ""),
                    new CpPracticeProblem("p-l3-topo-cses1681", "Game Routes", "CSES", "https://cses.fi/problemset/task/1681", "Medium", ""),
                    new CpPracticeProblem("p-l3-topo-atdpg", "Longest Path (AtCoder DP G)", "AtCoder", "https://atcoder.jp/contests/dp/tasks/dp_g", "Medium", "")
                ),
                4, List.of("l2-dfs", "l2-bfs"),
                List.of("Order DAG dependencies via Kahn's algorithm and report IMPOSSIBLE on directed cycles", "Run DP over DAGs for longest path and number of paths"),
                List.of("Running DAG DP without checking whether vertices are reachable from the start node", "Pushing all vertices instead of only indegree==0 vertices initially"),
                "Explore DP over condensed DAGs after Tarjan/Kosaraju SCC decomposition.", 2
            ),
            new CpTopic(
                "l3-advanced-dp", "3.8", "Advanced dynamic programming", CpLevel.LEVEL_3, "Advanced",
                "Master multi-dimensional DP categories: O(N log N) LIS, interval/range DP, digit DP, and game/probability DP.",
                List.of("Longest Increasing Subsequence (LIS) in O(N log N) via patience tails + binary search", "Longest Common Subsequence (LCS) and Edit Distance", "Interval DP: dp[l][r] iterating by increasing length len = 2..N", "Digit DP (tight flag + prefix state) and Game DP (minimax)"),
                List.of(
                    new CpResource("r-l3-adp-lis", "Longest Increasing Subsequence", "USACO Guide", "https://usaco.guide/gold/lis", ResourceType.GUIDE, "Advanced", "l3-advanced-dp",
                        "Covers O(N log N) LIS patience-sorting tails and sequence reconstruction."),
                    new CpResource("r-l3-adp-range", "Range DP", "USACO Guide", "https://usaco.guide/gold/dp-ranges", ResourceType.GUIDE, "Advanced", "l3-advanced-dp",
                        "Explains interval merging DP ordering from shorter intervals to longer ones."),
                    new CpResource("r-l3-adp-digit", "Digit DP", "USACO Guide", "https://usaco.guide/gold/digit-dp", ResourceType.GUIDE, "Advanced", "l3-advanced-dp",
                        "Teaches counting numbers in [L, R] with digit constraints using prefix memoization.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-adp-c01", "Longest Increasing Subsequence (AQU C01)", "AQU Bench", "https://cses.fi/problemset/task/1145", "Hard", "C01"),
                    new CpPracticeProblem("p-l3-adp-c02", "Longest Common Subsequence (AQU C02)", "AQU Bench", "https://atcoder.jp/contests/dp/tasks/dp_f", "Hard", "C02"),
                    new CpPracticeProblem("p-l3-adp-c03", "Edit Distance (AQU C03)", "AQU Bench", "https://cses.fi/problemset/task/1639", "Hard", "C03"),
                    new CpPracticeProblem("p-l3-adp-cses1744", "Rectangle Cutting", "CSES", "https://cses.fi/problemset/task/1744", "Medium", ""),
                    new CpPracticeProblem("p-l3-adp-cses1097", "Removal Game", "CSES", "https://cses.fi/problemset/task/1097", "Medium", ""),
                    new CpPracticeProblem("p-l3-adp-cf455a", "Boredom", "Codeforces", "https://codeforces.com/problemset/problem/455/A", "CF 1500", "")
                ),
                5, List.of("l2-basic-dp", "l2-binary-search"),
                List.of("Formulate interval, subsequence, and digit DP recurrences with exact loop orders", "Optimize O(N^2) LIS to O(N log N)"),
                List.of("Iterating l and r in naive top-to-bottom order in Interval DP before shorter subintervals [l][k] and [k+1][r] are computed", "Confusing strictly increasing (<) vs non-decreasing (<=) lower_bound in O(N log N) LIS"),
                "Tackle AtCoder Educational DP tasks J through T.", 3
            ),
            new CpTopic(
                "l3-bit-manipulation", "3.9", "Bit manipulation", CpLevel.LEVEL_3, "Advanced",
                "Represent subsets as integers and perform ultra-fast bitwise operations, subset iteration, and XOR arithmetic.",
                List.of("AND, OR, XOR, NOT, bit shifts (<<, >>, >>>)", "Testing/setting/clearing bit i: (mask >> i) & 1, mask | (1 << i)", "Enumerating all submasks of a mask in O(3^N) total across all masks", "Java BitSet / C++ std::bitset for N/64 word-parallel speedups"),
                List.of(
                    new CpResource("r-l3-bit-usaco", "Intro to Bitwise Operators", "USACO Guide", "https://usaco.guide/silver/intro-bitwise", ResourceType.GUIDE, "Advanced", "l3-bit-manipulation",
                        "Covers binary representation, XOR properties, and subset mask iteration."),
                    new CpResource("r-l3-bit-cp", "Bit Manipulation", "CP-Algorithms", "https://cp-algorithms.com/algebra/bit-manipulation.html", ResourceType.ARTICLE, "Advanced", "l3-bit-manipulation",
                        "Details bit tricks, popcount, lowest set bit (x & -x), and submask loops."),
                    new CpResource("r-l3-bit-sub", "Submask Enumeration", "CP-Algorithms", "https://cp-algorithms.com/algebra/all-submasks.html", ResourceType.ARTICLE, "Advanced", "l3-bit-manipulation",
                        "Proves O(3^N) complexity of iterating submasks with s = (s - 1) & m.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-bit-c08", "Count Subsets With Target Sum (AQU C08)", "AQU Bench", "https://cses.fi/problemset/task/1623", "Hard", "C08"),
                    new CpPracticeProblem("p-l3-bit-cses1146", "Counting Bits", "CSES", "https://cses.fi/problemset/task/1146", "Medium", ""),
                    new CpPracticeProblem("p-l3-bit-cses1650", "Range Xor Queries", "CSES", "https://cses.fi/problemset/task/1650", "Easy", "")
                ),
                3, List.of("l1-basic-math", "l0-conditions"),
                List.of("Use 1L << i (64-bit) safely when masks exceed 30 bits", "Enumerate subsets and submasks cleanly without recursion"),
                List.of("Writing 1 << i in 32-bit int when i >= 31 (causes overflow/undefined behavior in C++ and sign-bit bugs in Java)", "Operator precedence bug: a & 1 == 0 evaluates 1 == 0 first! Always parenthesize (a & 1) == 0"),
                "Study linear XOR basis (Gaussian elimination over GF(2)) for maximum subset XOR.", 0
            ),
            new CpTopic(
                "l3-bitmask-dp", "3.10", "Bitmask DP", CpLevel.LEVEL_3, "Advanced",
                "Encode visited sets of size N <= 20 as bitmasks inside DP states for TSP, assignment, and subset partitioning.",
                List.of("State dp[mask][last] for Hamiltonian paths and Traveling Salesman", "Submask-iteration DP: dp[mask] over all submasks in O(3^N)", "Matching / assignment DP reducing dp[i][mask] to O(N · 2^N)", "Broken-profile DP on narrow grids"),
                List.of(
                    new CpResource("r-l3-bmdp-usaco", "Bitmask DP", "USACO Guide", "https://usaco.guide/gold/dp-bitmasks", ResourceType.GUIDE, "Advanced", "l3-bitmask-dp",
                        "Covers TSP, elevator rides, and bitmask subset transitions."),
                    new CpResource("r-l3-bmdp-at", "AtCoder DP O — Matching", "AtCoder", "https://atcoder.jp/contests/dp/tasks/dp_o", ResourceType.ARTICLE, "Advanced", "l3-bitmask-dp",
                        "Canonical O(N * 2^N) bipartite matching count via bitmask DP.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-bmdp-cses1690", "Hamiltonian Flights", "CSES", "https://cses.fi/problemset/task/1690", "Hard", ""),
                    new CpPracticeProblem("p-l3-bmdp-cses1653", "Elevator Rides", "CSES", "https://cses.fi/problemset/task/1653", "Hard", ""),
                    new CpPracticeProblem("p-l3-bmdp-atdpo", "Matching (AtCoder DP O)", "AtCoder", "https://atcoder.jp/contests/dp/tasks/dp_o", "Hard", ""),
                    new CpPracticeProblem("p-l3-bmdp-atdpu", "Grouping (AtCoder DP U)", "AtCoder", "https://atcoder.jp/contests/dp/tasks/dp_u", "Hard", "")
                ),
                4, List.of("l3-bit-manipulation", "l2-basic-dp"),
                List.of("Model N <= 20 subset constraints as integer bitmasks", "Recognize when popcount(mask) removes an explicit index dimension from DP"),
                List.of("Allocating 2^22 arrays when N = 22 exceeds memory or time limits", "Forgetting to check (mask & (1 << u)) != 0 before transitioning out of vertex u"),
                "Study SOS (Sum over Subsets) DP in O(N · 2^N) for fast subset convolution.", 1
            ),
            new CpTopic(
                "l3-tree-algorithms", "3.11", "Tree algorithms", CpLevel.LEVEL_3, "Advanced",
                "Compute subtree sizes, tree diameters, Tree DP, and Euler-tour array flattenings on acyclic connected graphs.",
                List.of("Rooted tree DFS passing (u, parent) without needing a visited array", "Subtree aggregation and Tree DP (independent set / matching on trees)", "Tree diameter via two BFS/DFS passes or DP", "Euler tour flattening (tin[u]..tout[u]) converting subtree queries into array range queries"),
                List.of(
                    new CpResource("r-l3-tr-intro", "Introduction to Tree Algorithms", "USACO Guide", "https://usaco.guide/silver/intro-tree", ResourceType.GUIDE, "Advanced", "l3-tree-algorithms",
                        "Teaches rooted traversals, subtree sizes, and tree diameter."),
                    new CpResource("r-l3-tr-dp", "DP on Trees", "USACO Guide", "https://usaco.guide/gold/dp-trees", ResourceType.GUIDE, "Advanced", "l3-tree-algorithms",
                        "Covers subtree DP, rerooting DP, and independent sets on trees."),
                    new CpResource("r-l3-tr-euler", "Euler Tour Technique", "USACO Guide", "https://usaco.guide/gold/tree-euler", ResourceType.GUIDE, "Advanced", "l3-tree-algorithms",
                        "Maps subtrees onto contiguous segments for Fenwick or Segment tree queries.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-tr-cses1674", "Subordinates", "CSES", "https://cses.fi/problemset/task/1674", "Easy", ""),
                    new CpPracticeProblem("p-l3-tr-cses1131", "Tree Diameter", "CSES", "https://cses.fi/problemset/task/1131", "Medium", ""),
                    new CpPracticeProblem("p-l3-tr-cses1133", "Tree Distances II", "CSES", "https://cses.fi/problemset/task/1133", "Hard", ""),
                    new CpPracticeProblem("p-l3-tr-cf161d", "Distance in Tree", "Codeforces", "https://codeforces.com/problemset/problem/161/D", "CF 1800", "")
                ),
                4, List.of("l2-dfs", "l2-basic-dp"),
                List.of("Write subtree DP and rerooting (all-roots) DP in O(N)", "Flatten subtrees via Euler tour timestamps for range data structure queries"),
                List.of("Forgetting to guard against traversing back to parent in undirected tree adjacency lists", "Stack overflow on skewed 2×10^5 chain trees in Java without iterative DFS or stack sizing"),
                "Learn Heavy-Light Decomposition (HLD) and Centroid Decomposition in Level 4.", 2
            ),
            new CpTopic(
                "l3-binary-lifting", "3.12", "Binary lifting", CpLevel.LEVEL_3, "Advanced",
                "Precompute powers-of-two ancestor jumps up[u][k] in O(N log N) to jump any K steps up a tree or functional graph in O(log N).",
                List.of("Jump table recurrence: up[u][k] = up[up[u][k-1]][k-1]", "Bit-decomposing K to jump K ancestors in O(log K)", "Extending binary lifting to functional graphs (outdegree 1)", "Aggregating path min/max/sum along power-of-two jumps"),
                List.of(
                    new CpResource("r-l3-bl-cp", "LCA with Binary Lifting", "CP-Algorithms", "https://cp-algorithms.com/graph/lca_binary_lifting.html", ResourceType.ARTICLE, "Advanced", "l3-binary-lifting",
                        "Builds the O(N log N) up[u][j] binary-lifting table and ancestor queries."),
                    new CpResource("r-l3-bl-usaco", "Binary Jumping", "USACO Guide", "https://usaco.guide/plat/binary-jump", ResourceType.GUIDE, "Advanced", "l3-binary-lifting",
                        "Covers K-th ancestor queries, path aggregates, and functional graph jumping.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-bl-cses1687", "Company Queries I", "CSES", "https://cses.fi/problemset/task/1687", "Medium", ""),
                    new CpPracticeProblem("p-l3-bl-cses1750", "Planets Queries I", "CSES", "https://cses.fi/problemset/task/1750", "Medium", ""),
                    new CpPracticeProblem("p-l3-bl-cf609e", "MST for Each Edge (Path Max Lift)", "Codeforces", "https://codeforces.com/problemset/problem/609/E", "CF 2100", "")
                ),
                3, List.of("l3-tree-algorithms", "l3-bit-manipulation"),
                List.of("Answer K-th ancestor queries in O(log N) after O(N log N) preprocessing", "Track path maximum or sum along tree jumps"),
                List.of("Incorrect loop nesting when filling up[u][j]: j MUST be the outer loop so j-1 is finished for ALL vertices", "Handling out-of-tree ancestors inconsistently (use 0 or -1 sentinel cleanly)"),
                "Observe how binary lifting supports online path queries without HLD when paths are static.", 3
            ),
            new CpTopic(
                "l3-lca", "3.13", "Lowest Common Ancestor", CpLevel.LEVEL_3, "Advanced",
                "Find the deepest shared ancestor of any two tree nodes in O(log N) or O(1) to answer tree path distances and difference updates.",
                List.of("Equalizing node depths via binary lifting, then lifting both simultaneously", "Euler-tour tin/tout shortcut for isAncestor(u, v) in O(1)", "Tree path distance formula: depth[u] + depth[v] - 2 * depth[lca(u, v)]", "Tree difference arrays (+1 at u, +1 at v, -1 at lca, -1 at parent[lca])"),
                List.of(
                    new CpResource("r-l3-lca-cp", "Lowest Common Ancestor — Binary Lifting", "CP-Algorithms", "https://cp-algorithms.com/graph/lca_binary_lifting.html", ResourceType.ARTICLE, "Advanced", "l3-lca",
                        "Shows clean O(log N) LCA using tin/tout checks and binary lifting."),
                    new CpResource("r-l3-lca-euler", "LCA with Euler Tour + RMQ", "USACO Guide", "https://usaco.guide/gold/lca-euler", ResourceType.GUIDE, "Advanced", "l3-lca",
                        "Reduces LCA to Range Minimum Query over an Euler tour for O(1) query speed.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-lca-cses1688", "Company Queries II", "CSES", "https://cses.fi/problemset/task/1688", "Medium", ""),
                    new CpPracticeProblem("p-l3-lca-cses1135", "Distance Queries", "CSES", "https://cses.fi/problemset/task/1135", "Medium", ""),
                    new CpPracticeProblem("p-l3-lca-cses1136", "Counting Paths", "CSES", "https://cses.fi/problemset/task/1136", "Hard", ""),
                    new CpPracticeProblem("p-l3-lca-cf519e", "A and B and Lecture Rooms", "Codeforces", "https://codeforces.com/problemset/problem/519/E", "CF 2100", "")
                ),
                4, List.of("l3-binary-lifting"),
                List.of("Compute LCA and shortest tree distances between arbitrary node pairs in O(log N)", "Apply tree difference arrays to accumulate path additions in O(N + Q log N)"),
                List.of("Forgetting the u == v case before stepping both nodes up to just below LCA", "Missing the second -1 at parent(LCA) when applying node path difference arrays"),
                "Compare O(1) LCA via Farach-Colton-Bender / Sparse Table vs O(log N) binary lifting.", 0
            ),
            new CpTopic(
                "l3-range-queries", "3.14", "Range queries", CpLevel.LEVEL_3, "Advanced",
                "Select the optimal data structure (prefix sums, sparse table, Fenwick tree, segment tree, or Mo's offline) for static vs dynamic range queries.",
                List.of("Static vs point-update vs range-update problem classification", "Associative vs idempotent operations (min/max/gcd vs sum/xor)", "Offline query sorting (sweep line / Mo's algorithm)", "Coordinate compression when array indices reach 10^9"),
                List.of(
                    new CpResource("r-l3-rq-cses", "Range Queries Overview (CSES Ch. 9)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Advanced", "l3-range-queries",
                        "Contrasts prefix sums, sparse tables, Fenwick trees, and segment trees across query types."),
                    new CpResource("r-l3-rq-sqrt", "Square Root Decomposition & Mo's Algorithm", "CP-Algorithms", "https://cp-algorithms.com/data_structures/sqrt_decomposition.html", ResourceType.ARTICLE, "Advanced", "l3-range-queries",
                        "Introduces O(sqrt(N)) block partitioning and offline Mo's algorithm.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-rq-cses1652", "Forest Queries", "CSES", "https://cses.fi/problemset/task/1652", "Medium", ""),
                    new CpPracticeProblem("p-l3-rq-cses1734", "Distinct Values Queries", "CSES", "https://cses.fi/problemset/task/1734", "Hard", ""),
                    new CpPracticeProblem("p-l3-rq-cf295a", "Greg and Array", "Codeforces", "https://codeforces.com/problemset/problem/295/A", "CF 1500", "")
                ),
                3, List.of("l1-prefix-sums", "l2-binary-search"),
                List.of("Pick the simplest data structure matching query and update constraints", "Solve offline distinct-value queries using sweep-line + Fenwick or Mo's algorithm"),
                List.of("Reaching for a heavy lazy segment tree when static prefix sums or a sparse table suffice", "Ignoring Mo's Hilbert/snake sorting optimization on tight 2×10^5 constraints"),
                "Combine sweep-line events with range structures for 2D rectangle queries.", 1
            ),
            new CpTopic(
                "l3-fenwick-trees", "3.15", "Fenwick trees", CpLevel.LEVEL_3, "Advanced",
                "Support point updates and prefix sums/XORs in O(log N) with a compact 15-line Binary Indexed Tree.",
                List.of("Lowbit isolation trick: i & -i", "1-based indexing requirement (index 0 causes infinite loop in i += i & -i)", "Point update + range sum [l, r] = sum(r) - sum(l - 1)", "Counting inversions and binary lifting directly on a Fenwick tree in O(log N)"),
                List.of(
                    new CpResource("r-l3-bit-cp", "Fenwick Tree (Binary Indexed Tree)", "CP-Algorithms", "https://cp-algorithms.com/data_structures/fenwick.html", ResourceType.ARTICLE, "Advanced", "l3-fenwick-trees",
                        "Covers 1D, 2D, range-update/range-query Fenwick trees, and O(log N) search."),
                    new CpResource("r-l3-bit-cses", "Binary Indexed Tree (CSES Handbook Ch. 9)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Advanced", "l3-fenwick-trees",
                        "Demonstrates bit-based prefix-sum trees and comparison with segment trees.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-bit-cses1648", "Dynamic Range Sum Queries", "CSES", "https://cses.fi/problemset/task/1648", "Medium", ""),
                    new CpPracticeProblem("p-l3-bit-cses1651", "Range Update Queries", "CSES", "https://cses.fi/problemset/task/1651", "Medium", ""),
                    new CpPracticeProblem("p-l3-bit-cf61e", "Enemy is weak", "Codeforces", "https://codeforces.com/problemset/problem/61/E", "CF 1900", ""),
                    new CpPracticeProblem("p-l3-bit-cf1676h2", "Maximum Crossings (Hard Version)", "Codeforces", "https://codeforces.com/problemset/problem/1676/H2", "CF 1500", "")
                ),
                4, List.of("l3-range-queries", "l3-bit-manipulation"),
                List.of("Code a 1-indexed Fenwick tree from memory in under two minutes", "Count inversions in O(N log N) using coordinate compression + Fenwick"),
                List.of("Passing 0-based index 0 into add(idx, val), causing an infinite loop since 0 & -0 == 0", "Using Fenwick for arbitrary range minimum queries (which are not invertible like sum/xor)"),
                "Learn O(log N) Fenwick binary lifting for K-th order statistic.", 2
            ),
            new CpTopic(
                "l3-sparse-tables", "3.16", "Sparse tables", CpLevel.LEVEL_3, "Advanced",
                "Answer static idempotent range queries (min, max, GCD) in O(1) per query after O(N log N) preprocessing.",
                List.of("Precomputing st[j][i] over intervals of length 2^j", "O(1) overlap trick for idempotent ops (min/max/gcd/and/or) using k = log2(len)", "Disjoint / O(log N) query for non-idempotent associative operations", "Precomputing integer log2 table up to N"),
                List.of(
                    new CpResource("r-l3-st-cp", "Sparse Table", "CP-Algorithms", "https://cp-algorithms.com/data_structures/sparse-table.html", ResourceType.ARTICLE, "Advanced", "l3-sparse-tables",
                        "Explains O(N log N) build and O(1) RMQ queries with overlapping power-of-two blocks."),
                    new CpResource("r-l3-st-rmq", "Range Minimum Query", "CP-Algorithms", "https://cp-algorithms.com/sequences/rmq.html", ResourceType.ARTICLE, "Advanced", "l3-sparse-tables",
                        "Compares Sparse Table, Segment Tree, and O(N) Farach-Colton-Bender RMQ.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-st-cses1647", "Static Range Minimum Queries", "CSES", "https://cses.fi/problemset/task/1647", "Easy", ""),
                    new CpPracticeProblem("p-l3-st-cf475d", "CGCDSSQ", "Codeforces", "https://codeforces.com/problemset/problem/475/D", "CF 2000", ""),
                    new CpPracticeProblem("p-l3-st-cf547b", "Mike and Feet", "Codeforces", "https://codeforces.com/problemset/problem/547/B", "CF 1900", "")
                ),
                3, List.of("l3-range-queries", "l3-binary-lifting"),
                List.of("Build a Sparse Table cleanly and recognize idempotence (f(x, x) = x) as the requirement for O(1) queries", "Combine Sparse Table + Binary Search to count distinct GCD subarrays"),
                List.of("Trying to use O(1) overlapping queries for Range Sum (which double-counts the overlap!)", "Allocating st[N][20] instead of st[20][N], degrading CPU cache locality"),
                "Study Disjoint Sparse Tables for O(1) non-idempotent static range queries.", 3
            ),
            new CpTopic(
                "l3-segment-trees", "3.17", "Segment trees", CpLevel.LEVEL_3, "Advanced",
                "Handle arbitrary dynamic point/range updates and associative range queries in O(log N) with recursive or iterative segment trees.",
                List.of("4*N binary tree array representation (or 2*N iterative bottom-up)", "Build, point-update, and range-query in O(log N)", "Lazy propagation for range assignments and range additions", "Walking down a segment tree in O(log N) (first index >= X, maximum subarray sum)"),
                List.of(
                    new CpResource("r-l3-seg-cp", "Segment Tree", "CP-Algorithms", "https://cp-algorithms.com/data_structures/segment_tree.html", ResourceType.ARTICLE, "Advanced", "l3-segment-trees",
                        "Comprehensive guide covering standard, lazy, max-subarray, and persistent segment trees."),
                    new CpResource("r-l3-seg-edu", "Codeforces EDU: Segment Tree (Part 1 & 2)", "Codeforces EDU", "https://codeforces.com/edu/courses", ResourceType.COURSE, "Advanced", "l3-segment-trees",
                        "Guided video + practice progression from basic point updates to lazy propagation."),
                    new CpResource("r-l3-seg-ext", "More Applications of Segment Tree", "USACO Guide", "https://usaco.guide/plat/segtree-ext", ResourceType.GUIDE, "Advanced", "l3-segment-trees",
                        "Covers walking on segment trees and custom monoid merge nodes.")
                ),
                List.of(
                    new CpPracticeProblem("p-l3-seg-cses1649", "Dynamic Range Minimum Queries", "CSES", "https://cses.fi/problemset/task/1649", "Medium", ""),
                    new CpPracticeProblem("p-l3-seg-cses1143", "Hotel Queries", "CSES", "https://cses.fi/problemset/task/1143", "Medium", ""),
                    new CpPracticeProblem("p-l3-seg-cses1190", "Subarray Sum Queries", "CSES", "https://cses.fi/problemset/task/1190", "Hard", ""),
                    new CpPracticeProblem("p-l3-seg-cf339d", "Xenia and Bit Operations", "Codeforces", "https://codeforces.com/problemset/problem/339/D", "CF 1700", ""),
                    new CpPracticeProblem("p-l3-seg-cf380c", "Sereja and Brackets", "Codeforces", "https://codeforces.com/problemset/problem/380/C", "CF 2000", "")
                ),
                5, List.of("l3-range-queries", "l1-basic-recursion"),
                List.of("Design custom node structs + merge() functions for non-trivial range queries (brackets, max subarray)", "Implement lazy propagation pushing pending tags to children before descending"),
                List.of("Sizing tree array as 2*N instead of 4*N for recursive segment trees, causing out-of-bounds crashes", "Forgetting to compose vs overwrite lazy tags when mixing range add and range set"),
                "Move to Sparse Segment Trees, Persistent Segment Trees, and Segment Tree Beats in Level 4.", 0
            )
        );
    }
}
