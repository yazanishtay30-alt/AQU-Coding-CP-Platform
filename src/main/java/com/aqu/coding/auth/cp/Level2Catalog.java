package com.aqu.coding.auth.cp;

import java.util.List;

/** Level 2 — Intermediate Competitive Programming (13 modules). */
final class Level2Catalog {
    private Level2Catalog() { }

    static List<CpTopic> topics() {
        return List.of(
            new CpTopic(
                "l2-binary-search", "2.1", "Binary search", CpLevel.LEVEL_2, "Intermediate",
                "Search sorted arrays and monotonic answer spaces in O(log R) by writing bug-free predicate checks.",
                List.of("Lower bound / upper bound semantics", "Binary search on the answer over monotonic check(mid) predicates", "Invariant-based loop bounds: lo, hi, mid = lo + (hi - lo) / 2", "Real-valued binary search with fixed iteration count (~80 iterations)"),
                List.of(
                    new CpResource("r-l2-bs-usaco", "Binary Search on Monotonic Functions", "USACO Guide", "https://usaco.guide/silver/binary-search", ResourceType.GUIDE, "Intermediate", "l2-binary-search",
                        "Covers binary search on the answer, monotonic predicates, and exact boundary updates."),
                    new CpResource("r-l2-bs-arr", "Binary Search on Sorted Arrays", "USACO Guide", "https://usaco.guide/silver/binary-search-sorted-array", ResourceType.GUIDE, "Intermediate", "l2-binary-search",
                        "Teaches lower_bound, upper_bound, and counting elements in sorted ranges."),
                    new CpResource("r-l2-bs-cp", "Binary Search", "CP-Algorithms", "https://cp-algorithms.com/num_methods/binary_search.html", ResourceType.ARTICLE, "Intermediate", "l2-binary-search",
                        "Comprehensive treatment of discrete and continuous binary search invariants.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-bs-cses1620", "Factory Machines", "CSES", "https://cses.fi/problemset/task/1620", "Medium", ""),
                    new CpPracticeProblem("p-l2-bs-cses1085", "Array Division", "CSES", "https://cses.fi/problemset/task/1085", "Medium", ""),
                    new CpPracticeProblem("p-l2-bs-cf706b", "Interesting drink", "Codeforces", "https://codeforces.com/problemset/problem/706/B", "CF 1100", ""),
                    new CpPracticeProblem("p-l2-bs-cf1201c", "Maximum Median", "Codeforces", "https://codeforces.com/problemset/problem/1201/C", "CF 1400", ""),
                    new CpPracticeProblem("p-l2-bs-b04", "Binary Search (AQU B04)", "AQU Bench", "https://cses.fi/problemset/task/1620", "Medium", "B04")
                ),
                4, List.of("l1-sorting", "l1-searching"),
                List.of("Prove predicate monotonicity and write infinite-loop-free binary searches", "Solve minimax and threshold optimization problems in O(N log(maxAns))"),
                List.of("Infinite loop when lo + 1 == hi and mid = (lo + hi) / 2 causes lo = mid", "Integer overflow in (lo + hi) / 2 or inside the feasibility check(mid)"),
                "Study ternary search on unimodal functions and parallel binary search.", 0
            ),
            new CpTopic(
                "l2-backtracking", "2.2", "Recursion and backtracking", CpLevel.LEVEL_2, "Intermediate",
                "Explore exponential search spaces systematically by building partial states, pruning invalid branches, and undoing choices.",
                List.of("State space search with choose / recurse / unchoose pattern", "Constraint pruning (e.g., column and diagonal bitsets in N-Queens)", "Generating subsets, combinations, and permutations cleanly", "Estimating pruned tree size for N <= 20"),
                List.of(
                    new CpResource("r-l2-bt-usaco", "Complete Search with Recursion", "USACO Guide", "https://usaco.guide/bronze/complete-rec", ResourceType.GUIDE, "Intermediate", "l2-backtracking",
                        "Demonstrates backtracking on N-Queens, subset sums, and pruning heuristics."),
                    new CpResource("r-l2-bt-cses", "Backtracking (CSES Handbook Ch. 5)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Intermediate", "l2-backtracking",
                        "Details pruning techniques that accelerate grid path search by orders of magnitude.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-bt-cses1624", "Chessboard and Queens", "CSES", "https://cses.fi/problemset/task/1624", "Medium", ""),
                    new CpPracticeProblem("p-l2-bt-cses1625", "Grid Path Description", "CSES", "https://cses.fi/problemset/task/1625", "Hard", ""),
                    new CpPracticeProblem("p-l2-bt-cses1622", "Creating Strings", "CSES", "https://cses.fi/problemset/task/1622", "Easy", "")
                ),
                3, List.of("l1-basic-recursion"),
                List.of("Implement backtracking with clean state restoration and early symmetry/reachability pruning", "Know when search space exceeds ~10^7 states and requires DP or meet-in-the-middle"),
                List.of("Forgetting to revert shared state (visited flags or path list) after returning from recursion", "Skipping dead-end checks that split a grid into unreachable regions"),
                "Study Meet-in-the-Middle for N <= 40 subset problems (CSES 1628).", 1
            ),
            new CpTopic(
                "l2-stacks-queues", "2.3", "Stacks and queues", CpLevel.LEVEL_2, "Intermediate",
                "Use LIFO stacks, FIFO queues, and monotonic stacks/deques to solve bracket matching, BFS buffering, and nearest-smaller problems in O(N).",
                List.of("LIFO stack operations and bracket/expression validation", "FIFO queue and double-ended deque (ArrayDeque / std::deque)", "Monotonic stack for Next/Previous Smaller Element in O(N)", "Largest rectangle in histogram pattern"),
                List.of(
                    new CpResource("r-l2-sq-usaco", "Stacks & Monotonic Stacks", "USACO Guide", "https://usaco.guide/gold/stacks", ResourceType.GUIDE, "Intermediate", "l2-stacks-queues",
                        "Covers nearest smaller value, histogram area, and amortized O(N) monotonic stack proofs."),
                    new CpResource("r-l2-sq-cp", "Minimum Stack / Minimum Queue", "CP-Algorithms", "https://cp-algorithms.com/data_structures/stack_queue_modification.html", ResourceType.ARTICLE, "Intermediate", "l2-stacks-queues",
                        "Explains augmenting stacks and queues to support O(1) extremum queries.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-sq-b06", "Balanced Parentheses (AQU B06)", "AQU Bench", "https://cses.fi/problemset/task/1645", "Medium", "B06"),
                    new CpPracticeProblem("p-l2-sq-cses1645", "Nearest Smaller Values", "CSES", "https://cses.fi/problemset/task/1645", "Medium", ""),
                    new CpPracticeProblem("p-l2-sq-cses1142", "Advertisement", "CSES", "https://cses.fi/problemset/task/1142", "Hard", ""),
                    new CpPracticeProblem("p-l2-sq-cf547b", "Mike and Feet", "Codeforces", "https://codeforces.com/problemset/problem/547/B", "CF 1900", "")
                ),
                4, List.of("l1-basic-ds"),
                List.of("Recognize nearest-smaller/greater boundary problems solvable with a single monotonic stack", "Avoid Java legacy Stack class in favor of ArrayDeque"),
                List.of("Popping from an empty stack or forgetting to check stack emptiness before peeking", "Using synchronized java.util.Stack instead of ArrayDeque"),
                "Practice 2D maximum rectangle in binary matrix via per-row histogram stacks.", 2
            ),
            new CpTopic(
                "l2-linked-lists", "2.4", "Linked lists", CpLevel.LEVEL_2, "Intermediate",
                "Understand node pointer manipulation, O(1) splicing, cycle detection, and doubly-linked list + map hybrids (LRU / array removals).",
                List.of("Singly and doubly linked nodes and dummy sentinel heads", "O(1) insertion/deletion given a node iterator or index array (next[]/prev[])", "Floyd's tortoise-and-hare cycle detection in O(1) space", "Functional graph vs pointer-based linked simulation"),
                List.of(
                    new CpResource("r-l2-ll-cp", "Tortoise and Hare Cycle Detection", "CP-Algorithms", "https://cp-algorithms.com/others/tortoise_and_hare.html", ResourceType.ARTICLE, "Intermediate", "l2-linked-lists",
                        "Explains Floyd's and Brent's two-pointer cycle detection in linked structures."),
                    new CpResource("r-l2-ll-cpp", "std::list Reference", "cppreference", "https://en.cppreference.com/w/cpp/container/list", ResourceType.DOCUMENTATION, "Intermediate", "l2-linked-lists",
                        "Reference on doubly linked lists, splice, and iterator stability."),
                    new CpResource("r-l2-ll-py", "Python Data Structures (Lists & Deques)", "Python Docs", "https://docs.python.org/3/tutorial/datastructures.html", ResourceType.DOCUMENTATION, "Intermediate", "l2-linked-lists",
                        "Details sequences, deques, and list operation complexities.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-ll-cses2162", "Josephus Problem I", "CSES", "https://cses.fi/problemset/task/2162", "Medium", ""),
                    new CpPracticeProblem("p-l2-ll-cses1751", "Planets Cycles", "CSES", "https://cses.fi/problemset/task/1751", "Medium", ""),
                    new CpPracticeProblem("p-l2-ll-cf1669f", "Eating Candies (Two-End Simulation)", "Codeforces", "https://codeforces.com/problemset/problem/1669/F", "CF 1100", "")
                ),
                3, List.of("l1-basic-ds"),
                List.of("Simulate array-backed doubly linked lists using next[] and prev[] integer arrays for zero allocation overhead", "Detect cycles and cycle entry points cleanly"),
                List.of("Losing the reference to the rest of the list when reversing or relinking pointers", "Using linked lists for random indexing when O(1) index access is needed"),
                "Combine a doubly linked list with a HashMap to implement an O(1) LRU cache.", 3
            ),
            new CpTopic(
                "l2-sets-maps", "2.5", "Sets and maps", CpLevel.LEVEL_2, "Intermediate",
                "Use balanced BSTs (TreeSet/TreeMap, std::set/std::map) and hash tables for O(log N) order statistics and O(1) lookup.",
                List.of("Hash tables (O(1) average) vs balanced trees (O(log N) ordered with lower/upper bounds)", "Multisets for duplicate-aware dynamic insertion and removal", "Anti-hash-collision traps in unordered_map (custom splitmix64 hash in C++)", "Coordinate compression with sorted unique arrays or maps"),
                List.of(
                    new CpResource("r-l2-sm-sorted", "Intro to Sorted Sets", "USACO Guide", "https://usaco.guide/gold/intro-sorted-sets", ResourceType.GUIDE, "Intermediate", "l2-sets-maps",
                        "Demonstrates lower_bound, upper_bound, and maintaining dynamic intervals in ordered sets."),
                    new CpResource("r-l2-sm-hash", "Hashmaps & Anti-Hash Tricks", "USACO Guide", "https://usaco.guide/gold/hashmaps", ResourceType.GUIDE, "Intermediate", "l2-sets-maps",
                        "Covers hash table usage and avoiding O(N^2) blowup against adversarial test inputs."),
                    new CpResource("r-l2-sm-cpp", "std::unordered_map Reference", "cppreference", "https://en.cppreference.com/w/cpp/container/unordered_map", ResourceType.DOCUMENTATION, "Intermediate", "l2-sets-maps",
                        "Documents bucket layout, custom hashers, and lookup complexity.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-sm-cses1091", "Concert Tickets", "CSES", "https://cses.fi/problemset/task/1091", "Medium", ""),
                    new CpPracticeProblem("p-l2-sm-cses1163", "Traffic Lights", "CSES", "https://cses.fi/problemset/task/1163", "Medium", ""),
                    new CpPracticeProblem("p-l2-sm-cf1538c", "Number of Pairs", "Codeforces", "https://codeforces.com/problemset/problem/1538/C", "CF 1300", ""),
                    new CpPracticeProblem("p-l2-sm-cf1208b", "Uniqueness", "Codeforces", "https://codeforces.com/problemset/problem/1208/B", "CF 1500", "")
                ),
                4, List.of("l1-basic-ds", "l1-sorting"),
                List.of("Use TreeMap/multiset ceiling and floor queries to match tickets, intervals, and dynamic gaps", "Defend hash maps against predictable collision attacks"),
                List.of("Calling global lower_bound(s.begin(), s.end(), x) on a std::set instead of s.lower_bound(x), which degrades to O(N)", "Using erase(val) on a C++ multiset when you only wanted to erase one copy (use erase(find(val)))"),
                "Explore GNU PBDS order_of_key / find_by_order indexed sets in C++.", 0
            ),
            new CpTopic(
                "l2-heaps", "2.6", "Heaps / priority queues", CpLevel.LEVEL_2, "Intermediate",
                "Maintain the running minimum or maximum dynamically in O(log N) per push/pop for greedy scheduling and graph algorithms.",
                List.of("Binary heap invariant and O(log N) insert / extract-min / O(1) peek", "Min-heap vs max-heap comparators across Java, C++, and Python", "Two-heap technique for dynamic running medians", "Lazy deletion trick when arbitrary removal isn't directly supported"),
                List.of(
                    new CpResource("r-l2-hp-usaco", "Priority Queues", "USACO Guide", "https://usaco.guide/silver/priority-queues", ResourceType.GUIDE, "Intermediate", "l2-heaps",
                        "Teaches priority queue scheduling, room allocation, and multi-event simulation."),
                    new CpResource("r-l2-hp-cpp", "std::priority_queue Reference", "cppreference", "https://en.cppreference.com/w/cpp/container/priority_queue", ResourceType.DOCUMENTATION, "Intermediate", "l2-heaps",
                        "Details max-heap default, std::greater min-heap syntax, and container adapters.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-hp-cses1164", "Room Allocation", "CSES", "https://cses.fi/problemset/task/1164", "Medium", ""),
                    new CpPracticeProblem("p-l2-hp-cses1161", "Stick Divisions", "CSES", "https://cses.fi/problemset/task/1161", "Medium", ""),
                    new CpPracticeProblem("p-l2-hp-cf1526c2", "Potions (Hard Version)", "Codeforces", "https://codeforces.com/problemset/problem/1526/C2", "CF 1600", "")
                ),
                3, List.of("l2-stacks-queues"),
                List.of("Solve interval allocation, Huffman-style merging, and regret-greedy problems with heaps", "Implement lazy-deletion priority queues cleanly"),
                List.of("Confusing max-heap default in C++ with min-heap default in Java/Python", "Iterating over a PriorityQueue expecting sorted order (it is only heap-ordered)"),
                "Study slope-trick priority queue DP tricks at Level 4.", 1
            ),
            new CpTopic(
                "l2-greedy", "2.7", "Greedy algorithms", CpLevel.LEVEL_2, "Intermediate",
                "Prove and implement interval scheduling, sweep-line greedy, exchange arguments, and priority-queue regret greedy.",
                List.of("Interval scheduling by earliest finish time", "Sweep line events (arrivals vs departures)", "Exchange arguments for task deadline ordering (CSES Tasks and Deadlines)", "Greedy with regret (undoing worst previous decision via a heap)"),
                List.of(
                    new CpResource("r-l2-gr-usaco", "Greedy Algorithms with Sorting", "USACO Guide", "https://usaco.guide/silver/greedy-sorting", ResourceType.GUIDE, "Intermediate", "l2-greedy",
                        "Formalizes interval scheduling, deadline minimization, and exchange-argument proofs."),
                    new CpResource("r-l2-gr-sched", "Scheduling on One Machine", "CP-Algorithms", "https://cp-algorithms.com/schedules/schedule_one_machine.html", ResourceType.ARTICLE, "Intermediate", "l2-greedy",
                        "Derives optimal ordering criteria via pairwise adjacent swaps.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-gr-cses1629", "Movie Festival", "CSES", "https://cses.fi/problemset/task/1629", "Medium", ""),
                    new CpPracticeProblem("p-l2-gr-cses1630", "Tasks and Deadlines", "CSES", "https://cses.fi/problemset/task/1630", "Medium", ""),
                    new CpPracticeProblem("p-l2-gr-cses1632", "Movie Festival II", "CSES", "https://cses.fi/problemset/task/1632", "Hard", ""),
                    new CpPracticeProblem("p-l2-gr-cf1551c", "Interesting Story", "Codeforces", "https://codeforces.com/problemset/problem/1551/C", "CF 1500", "")
                ),
                4, List.of("l1-greedy-fundamentals", "l2-heaps"),
                List.of("Formulate adjacent-swap exchange arguments to verify greedy sorting keys", "Apply K-worker interval scheduling using ordered sets or heaps"),
                List.of("Sorting intervals by start time or length instead of earliest end time for max disjoint intervals", "Missing tie-breakers when sweep events occur at the exact same timestamp"),
                "Study matroid intuition for why Kruskal's and unit-job scheduling work greedily.", 2
            ),
            new CpTopic(
                "l2-graph-fundamentals", "2.8", "Graph fundamentals", CpLevel.LEVEL_2, "Intermediate",
                "Model networks, grids, and state transitions as vertices and edges using adjacency lists.",
                List.of("Directed vs undirected, weighted vs unweighted graphs, trees, and DAGs", "Adjacency list vs adjacency matrix space/time tradeoffs", "Representing 2D grids implicitly via 4-direction / 8-direction delta arrays", "Vertex degrees, self-loops, and parallel edges"),
                List.of(
                    new CpResource("r-l2-gf-usaco", "Introduction to Graphs", "USACO Guide", "https://usaco.guide/bronze/intro-graphs", ResourceType.GUIDE, "Intermediate", "l2-graph-fundamentals",
                        "Introduces graph terminology, adjacency representations, and functional graphs."),
                    new CpResource("r-l2-gf-cses", "Graphs (CSES Handbook Ch. 11)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Intermediate", "l2-graph-fundamentals",
                        "Covers adjacency lists, edge lists, and graph modeling fundamentals.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-gf-cses1666", "Building Roads (Modeling)", "CSES", "https://cses.fi/problemset/task/1666", "Easy", ""),
                    new CpPracticeProblem("p-l2-gf-cf1791g1", "Teleporters (Easy Version)", "Codeforces", "https://codeforces.com/problemset/problem/1791/G1", "CF 1100", ""),
                    new CpPracticeProblem("p-l2-gf-cf977e", "Cyclic Components", "Codeforces", "https://codeforces.com/problemset/problem/977/E", "CF 1500", "")
                ),
                3, List.of("l1-basic-ds", "l1-basic-recursion"),
                List.of("Build adjacency lists in O(V + E) and model implicit grids without constructing explicit edge lists", "Recognize special graph families: trees (E = V - 1), bipartite graphs, and functional graphs"),
                List.of("Using an O(V^2) adjacency matrix when V = 10^5, causing Memory Limit Exceeded", "Adding undirected edges in only one direction u -> v without v -> u"),
                "Understand graph modeling on non-obvious state spaces (e.g., (vertex, parity) layered graphs).", 3
            ),
            new CpTopic(
                "l2-bfs", "2.9", "BFS", CpLevel.LEVEL_2, "Intermediate",
                "Traverse graphs layer-by-layer in O(V + E) to compute minimum-edge paths and multi-source distances.",
                List.of("Queue-driven breadth-first expansion and distance arrays", "Marking visited on enqueue (not dequeue) to prevent duplicate pushes", "Multi-source BFS from multiple starting points simultaneously", "Path reconstruction using parent[] pointers"),
                List.of(
                    new CpResource("r-l2-bfs-cp", "Breadth-First Search", "CP-Algorithms", "https://cp-algorithms.com/graph/breadth-first-search.html", ResourceType.ARTICLE, "Intermediate", "l2-bfs",
                        "Explains BFS queue mechanics, shortest unweighted paths, and parent tracking."),
                    new CpResource("r-l2-bfs-usaco", "Unweighted Shortest Paths", "USACO Guide", "https://usaco.guide/gold/unweighted-shortest-paths", ResourceType.GUIDE, "Intermediate", "l2-bfs",
                        "Covers single-source BFS, grid shortest paths, and multi-source BFS patterns.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-bfs-c05", "Graph Shortest Hops (AQU C05)", "AQU Bench", "https://cses.fi/problemset/task/1667", "Hard", "C05"),
                    new CpPracticeProblem("p-l2-bfs-cses1193", "Labyrinth", "CSES", "https://cses.fi/problemset/task/1193", "Medium", ""),
                    new CpPracticeProblem("p-l2-bfs-cses1667", "Message Route", "CSES", "https://cses.fi/problemset/task/1667", "Medium", ""),
                    new CpPracticeProblem("p-l2-bfs-cses1194", "Monsters", "CSES", "https://cses.fi/problemset/task/1194", "Hard", ""),
                    new CpPracticeProblem("p-l2-bfs-cf520b", "Two Buttons", "Codeforces", "https://codeforces.com/problemset/problem/520/B", "CF 1400", "")
                ),
                4, List.of("l2-graph-fundamentals", "l2-stacks-queues"),
                List.of("Find shortest paths in unweighted graphs and grids with exact path reconstruction", "Solve simultaneous wave propagation using multi-source BFS"),
                List.of("Marking nodes visited when popping from the queue instead of when pushing, causing O(E^2) duplicate insertions", "Using BFS on weighted edges with unequal weights"),
                "Learn 0-1 BFS with a deque when edge weights are strictly 0 or 1.", 0
            ),
            new CpTopic(
                "l2-dfs", "2.10", "DFS", CpLevel.LEVEL_2, "Intermediate",
                "Explore graphs deeply to detect cycles, check bipartiteness (2-coloring), flood-fill grids, and compute entry/exit timestamps.",
                List.of("Recursive and iterative DFS traversal in O(V + E)", "Flood fill on 2D grids", "2-coloring bipartite check with DFS", "3-color cycle detection in directed graphs (unvisited / visiting / visited)"),
                List.of(
                    new CpResource("r-l2-dfs-cp", "Depth-First Search", "CP-Algorithms", "https://cp-algorithms.com/graph/depth-first-search.html", ResourceType.ARTICLE, "Intermediate", "l2-dfs",
                        "Covers DFS recursion, entry/exit timestamps, and edge classification."),
                    new CpResource("r-l2-dfs-usaco", "Graph Traversal", "USACO Guide", "https://usaco.guide/silver/graph-traversal", ResourceType.GUIDE, "Intermediate", "l2-dfs",
                        "Demonstrates DFS for connected components and bipartite checks."),
                    new CpResource("r-l2-dfs-flood", "Flood Fill", "USACO Guide", "https://usaco.guide/silver/flood-fill", ResourceType.GUIDE, "Intermediate", "l2-dfs",
                        "Covers recursive and stack-based 2D grid flood fill.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-dfs-cses1668", "Building Teams", "CSES", "https://cses.fi/problemset/task/1668", "Medium", ""),
                    new CpPracticeProblem("p-l2-dfs-cses1669", "Round Trip", "CSES", "https://cses.fi/problemset/task/1669", "Medium", ""),
                    new CpPracticeProblem("p-l2-dfs-cf580c", "Kefa and Park", "Codeforces", "https://codeforces.com/problemset/problem/580/C", "CF 1500", ""),
                    new CpPracticeProblem("p-l2-dfs-cf1365d", "Solve The Maze", "Codeforces", "https://codeforces.com/problemset/problem/1365/D", "CF 1700", "")
                ),
                4, List.of("l2-graph-fundamentals", "l2-backtracking"),
                List.of("Detect and reconstruct cycles in both undirected and directed graphs", "Verify bipartiteness using 2-coloring and traverse large grids without stack overflow"),
                List.of("Hitting StackOverflowError in Java on N = 10^5 path graphs (use an explicit stack or iterative DFS when depth is large)", "Treating directed back-edges the same as undirected parent edges when detecting cycles"),
                "Use Euler tour entry/exit times (tin/tout) to test ancestor relationships in O(1).", 1
            ),
            new CpTopic(
                "l2-connected-components", "2.11", "Connected components", CpLevel.LEVEL_2, "Intermediate",
                "Partition graphs into maximal connected regions, count islands, and link disjoint components cleanly.",
                List.of("Finding all connected components via repeated DFS/BFS launches", "Labeling component IDs per vertex in O(V + E)", "Minimum edges needed to connect K components (K - 1)", "Grid island counting and region sizing"),
                List.of(
                    new CpResource("r-l2-cc-cp", "Search for Connected Components", "CP-Algorithms", "https://cp-algorithms.com/graph/search-for-connected-components.html", ResourceType.ARTICLE, "Intermediate", "l2-connected-components",
                        "Presents clean component discovery and labeling in O(V + E)."),
                    new CpResource("r-l2-cc-usaco", "Graph Traversal & Components", "USACO Guide", "https://usaco.guide/silver/graph-traversal", ResourceType.GUIDE, "Intermediate", "l2-connected-components",
                        "Walks through component counting and connecting components.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-cc-cses1192", "Counting Rooms", "CSES", "https://cses.fi/problemset/task/1192", "Easy", ""),
                    new CpPracticeProblem("p-l2-cc-cses1666", "Building Roads", "CSES", "https://cses.fi/problemset/task/1666", "Easy", ""),
                    new CpPracticeProblem("p-l2-cc-cf977e", "Cyclic Components", "Codeforces", "https://codeforces.com/problemset/problem/977/E", "CF 1500", "")
                ),
                3, List.of("l2-bfs", "l2-dfs"),
                List.of("Compute component counts, sizes, and vertex memberships in linear time", "Recognize when dynamic edge additions call for DSU in Level 3"),
                List.of("Resetting the visited array inside the component loop instead of once before the loop", "Ignoring isolated vertices with degree 0 when looping over edges instead of vertices 1..N"),
                "Preview Strong Connectivity (SCC) for directed graphs in Level 4.", 2
            ),
            new CpTopic(
                "l2-basic-shortest-paths", "2.12", "Basic shortest paths", CpLevel.LEVEL_2, "Intermediate",
                "Understand shortest path properties in unweighted, 0-1 weighted, and tree graphs before tackling general weighted graphs.",
                List.of("Edge relaxation intuition: dist[v] > dist[u] + w", "Unweighted shortest paths via BFS", "0-1 BFS using a deque (weight 0 pushed front, weight 1 pushed back)", "Shortest paths on DAGs via topological order"),
                List.of(
                    new CpResource("r-l2-sp-01", "0-1 BFS", "CP-Algorithms", "https://cp-algorithms.com/graph/01_bfs.html", ResourceType.ARTICLE, "Intermediate", "l2-basic-shortest-paths",
                        "Demonstrates O(V + E) shortest paths when weights are strictly {0, 1} using a deque."),
                    new CpResource("r-l2-sp-usaco", "Unweighted Shortest Paths", "USACO Guide", "https://usaco.guide/gold/unweighted-shortest-paths", ResourceType.GUIDE, "Intermediate", "l2-basic-shortest-paths",
                        "Covers BFS distance guarantees and shortest-path state graphs.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-sp-c05", "Graph Shortest Hops (AQU C05)", "AQU Bench", "https://cses.fi/problemset/task/1667", "Hard", "C05"),
                    new CpPracticeProblem("p-l2-sp-cses1667", "Message Route", "CSES", "https://cses.fi/problemset/task/1667", "Medium", ""),
                    new CpPracticeProblem("p-l2-sp-cf1037d", "Valid BFS?", "Codeforces", "https://codeforces.com/problemset/problem/1037/D", "CF 1700", "")
                ),
                3, List.of("l2-bfs"),
                List.of("Choose between BFS, 0-1 BFS, and weighted algorithms based on edge weight constraints", "Initialize unreachable distances with a safe INF value without overflow"),
                List.of("Using INF = Integer.MAX_VALUE and then computing INF + weight, wrapping to negative infinity", "Assuming first visit in 0-1 BFS cannot be improved by a subsequent 0-weight edge"),
                "Advance directly into Dijkstra, Bellman-Ford, and Floyd-Warshall in Level 3.", 3
            ),
            new CpTopic(
                "l2-basic-dp", "2.13", "Basic dynamic programming", CpLevel.LEVEL_2, "Intermediate",
                "Eliminate overlapping recursion by defining clear DP states, base cases, and transition orderings (1D, grids, and knapsack).",
                List.of("Optimal substructure and overlapping subproblems", "Top-down memoization vs bottom-up tabulation", "Classic patterns: Frog/Climbing Stairs, Coin Change, 0/1 Knapsack, Grid Paths", "Rolling array space optimization (2D -> 1D)"),
                List.of(
                    new CpResource("r-l2-dp-usaco", "Introduction to DP", "USACO Guide", "https://usaco.guide/gold/intro-dp", ResourceType.GUIDE, "Intermediate", "l2-basic-dp",
                        "Teaches state design, pull vs push transitions, and avoiding overlapping recomputation."),
                    new CpResource("r-l2-dp-cp", "Introduction to Dynamic Programming", "CP-Algorithms", "https://cp-algorithms.com/dynamic_programming/intro-to-dp.html", ResourceType.ARTICLE, "Intermediate", "l2-basic-dp",
                        "Breaks down core DP formulations and recursion-to-tabulation steps."),
                    new CpResource("r-l2-dp-knap", "Knapsack DP", "USACO Guide", "https://usaco.guide/gold/knapsack", ResourceType.GUIDE, "Intermediate", "l2-basic-dp",
                        "Covers 0/1 knapsack, unbounded coin combinations, and loop-order distinctions.")
                ),
                List.of(
                    new CpPracticeProblem("p-l2-dp-b10", "Maximum Subarray Sum (AQU B10)", "AQU Bench", "https://cses.fi/problemset/task/1643", "Medium", "B10"),
                    new CpPracticeProblem("p-l2-dp-c04", "0/1 Knapsack (AQU C04)", "AQU Bench", "https://atcoder.jp/contests/dp/tasks/dp_d", "Hard", "C04"),
                    new CpPracticeProblem("p-l2-dp-c06", "Minimum Coin Change (AQU C06)", "AQU Bench", "https://cses.fi/problemset/task/1634", "Hard", "C06"),
                    new CpPracticeProblem("p-l2-dp-atdpa", "Frog 1", "AtCoder", "https://atcoder.jp/contests/dp/tasks/dp_a", "Easy", ""),
                    new CpPracticeProblem("p-l2-dp-cses1633", "Dice Combinations", "CSES", "https://cses.fi/problemset/task/1633", "Easy", ""),
                    new CpPracticeProblem("p-l2-dp-cses1158", "Book Shop", "CSES", "https://cses.fi/problemset/task/1158", "Medium", "")
                ),
                5, List.of("l2-backtracking", "l1-prefix-sums"),
                List.of("Define state dp[...] in plain English before writing transition loops", "Distinguish 0/1 knapsack (backward weight loop) from unbounded knapsack (forward weight loop)"),
                List.of("Iterating weight forwards in 0/1 knapsack, accidentally reusing the same item multiple times", "Forgetting modulo 10^9 + 7 inside counting DP transitions"),
                "Practice the full AtCoder Educational DP Contest (A through I).", 0
            )
        );
    }
}
