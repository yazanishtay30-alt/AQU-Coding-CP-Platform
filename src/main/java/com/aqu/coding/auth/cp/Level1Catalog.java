package com.aqu.coding.auth.cp;

import java.util.List;

/** Level 1 — Beginner Competitive Programming (11 modules). */
final class Level1Catalog {
    private Level1Catalog() { }

    static List<CpTopic> topics() {
        return List.of(
            new CpTopic(
                "l1-problem-solving", "1.1", "Basic problem solving", CpLevel.LEVEL_1, "Beginner",
                "Bridge language syntax and algorithmic thinking through simulation, casework, and ad-hoc reasoning.",
                List.of("Translating word problems into clean state transitions", "Simulation of step-by-step processes", "Exhaustive casework and symmetry reduction", "Ad-hoc observations and invariants"),
                List.of(
                    new CpResource("r-l1-ps-intro", "Introduction to Competitive Programming", "USACO Guide", "https://usaco.guide/general/intro-cp", ResourceType.GUIDE, "Beginner", "l1-problem-solving",
                        "Explains how contest problems are structured and how to approach unfamiliar statements."),
                    new CpResource("r-l1-ps-sim", "Simulation", "USACO Guide", "https://usaco.guide/bronze/simulation", ResourceType.GUIDE, "Beginner", "l1-problem-solving",
                        "Step-by-step patterns for directly modeling processes described in problem statements."),
                    new CpResource("r-l1-ps-case", "Casework & Ad Hoc", "USACO Guide", "https://usaco.guide/bronze/casework", ResourceType.GUIDE, "Beginner", "l1-problem-solving",
                        "Shows how to split complex conditions cleanly without missing corner cases.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-ps-cf158a", "Next Round", "Codeforces", "https://codeforces.com/problemset/problem/158/A", "CF 800", ""),
                    new CpPracticeProblem("p-l1-ps-cf282a", "Bit++", "Codeforces", "https://codeforces.com/problemset/problem/282/A", "CF 800", ""),
                    new CpPracticeProblem("p-l1-ps-cf50a", "Domino piling", "Codeforces", "https://codeforces.com/problemset/problem/50/A", "CF 800", "")
                ),
                4, List.of("l0-debugging", "l0-complexity"),
                List.of("Read constraints carefully, verify edge cases on paper, and implement clean simulations", "Spot invariants that avoid unnecessary simulation"),
                List.of("Jumping into coding before checking small hand-worked examples", "Overcomplicating simple simulation problems when direct state tracking fits in O(N)"),
                "Read USACO Guide Bronze Ad Hoc module for non-standard observation puzzles.", 0
            ),
            new CpTopic(
                "l1-arrays-strings", "1.2", "Arrays and strings", CpLevel.LEVEL_1, "Beginner",
                "Apply frequency tables, in-place shifts, anagram counting, and cyclic indexing patterns on sequences.",
                List.of("Frequency histograms for characters and bounded integers", "Subarray vs subsequence definitions", "In-place array rotations and reversals", "Duplicate detection and second-extremum scans"),
                List.of(
                    new CpResource("r-l1-as-adhoc", "Ad Hoc Problems", "USACO Guide", "https://usaco.guide/bronze/ad-hoc", ResourceType.GUIDE, "Beginner", "l1-arrays-strings",
                        "Array and string reasoning patterns common in Division 3 / Bronze contests."),
                    new CpResource("r-l1-as-cses", "Introductory Sequences (CSES)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Beginner", "l1-arrays-strings",
                        "Covers clean sequence processing and memory-conscious array design.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-as-b07", "Anagram Check (AQU B07)", "AQU Bench", "https://codeforces.com/problemset/problem/281/A", "Medium", "B07"),
                    new CpPracticeProblem("p-l1-as-b08", "First Unique Character (AQU B08)", "AQU Bench", "https://codeforces.com/problemset/problem/266/A", "Medium", "B08"),
                    new CpPracticeProblem("p-l1-as-b05", "Rotate Right (AQU B05)", "AQU Bench", "https://codeforces.com/problemset/problem/136/A", "Medium", "B05"),
                    new CpPracticeProblem("p-l1-as-cf339a", "Helpful Maths", "Codeforces", "https://codeforces.com/problemset/problem/339/A", "CF 800", "")
                ),
                4, List.of("l0-arrays", "l0-strings"),
                List.of("Use frequency tables to solve anagram and uniqueness checks in O(N)", "Manipulate indices cleanly for array rotations and palindrome symmetries"),
                List.of("Using nested O(N^2) scans for frequency checks when a 26-letter or hash table runs in O(N)", "Failing on negative values when indexing directly into frequency arrays"),
                "Explore coordinate compression when array values span up to 10^9.", 1
            ),
            new CpTopic(
                "l1-sorting", "1.3", "Sorting", CpLevel.LEVEL_1, "Beginner",
                "Order elements in O(N log N) and write custom comparators to unlock fast grouping, deduplication, and greedy scheduling.",
                List.of("O(N log N) library sorting vs O(N^2) quadratic sorts", "Custom comparators and tie-breaking rules", "Counting distinct elements after sorting", "Merge routine for two sorted sequences"),
                List.of(
                    new CpResource("r-l1-sort-bronze", "Introduction to Sorting", "USACO Guide", "https://usaco.guide/bronze/intro-sorting", ResourceType.GUIDE, "Beginner", "l1-sorting",
                        "Shows how built-in sorting simplifies distinct counting, pairing, and ordering tasks."),
                    new CpResource("r-l1-sort-custom", "Custom Comparators & Coordinate Compression", "USACO Guide", "https://usaco.guide/silver/sorting-custom", ResourceType.GUIDE, "Beginner", "l1-sorting",
                        "Teaches strict weak ordering comparators in C++ and Java.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-sort-b01", "Sort Ascending (AQU B01)", "AQU Bench", "https://cses.fi/problemset/task/1621", "Medium", "B01"),
                    new CpPracticeProblem("p-l1-sort-b02", "Unique Sorted Values (AQU B02)", "AQU Bench", "https://cses.fi/problemset/task/1621", "Medium", "B02"),
                    new CpPracticeProblem("p-l1-sort-c07", "Merge Two Sorted Arrays (AQU C07)", "AQU Bench", "https://cses.fi/problemset/task/1084", "Hard", "C07"),
                    new CpPracticeProblem("p-l1-sort-cses1621", "Distinct Numbers", "CSES", "https://cses.fi/problemset/task/1621", "Easy", "")
                ),
                4, List.of("l0-arrays", "l0-complexity"),
                List.of("Sort primitives and custom pairs/objects using library routines", "Ensure Java int[] isn't hit by Arrays.sort worst-case quicksort on adversarial tests (use Integer[] or shuffle)"),
                List.of("Writing non-transitive comparators (returning <= instead of < in C++), causing undefined crashes", "Using Arrays.sort(int[]) on Codeforces hackable inputs without shuffling or using collections"),
                "Study counting sort, radix sort, and inversion counting via merge sort.", 2
            ),
            new CpTopic(
                "l1-searching", "1.4", "Searching", CpLevel.LEVEL_1, "Beginner",
                "Scan search spaces systematically via linear search, complete search (brute force), and sorted lookup.",
                List.of("Linear search and sentinel patterns", "Complete search over pairs, triples, and small permutations", "Transitioning from O(N) linear scan to O(log N) binary lookup on sorted arrays", "Pruning impossible branches early"),
                List.of(
                    new CpResource("r-l1-search-complete", "Basic Complete Search", "USACO Guide", "https://usaco.guide/bronze/intro-complete", ResourceType.GUIDE, "Beginner", "l1-searching",
                        "Covers enumerating candidate pairs, triples, and bounded search spaces cleanly."),
                    new CpResource("r-l1-search-bs", "Binary Search Foundations", "CP-Algorithms", "https://cp-algorithms.com/num_methods/binary_search.html", ResourceType.ARTICLE, "Beginner", "l1-searching",
                        "Introduces exact lookup in monotonic sorted sequences.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-search-a12", "Linear Search (AQU A12)", "AQU Bench", "https://cses.fi/problemset/task/1640", "Easy", "A12"),
                    new CpPracticeProblem("p-l1-search-b04", "Binary Search (AQU B04)", "AQU Bench", "https://cses.fi/problemset/task/1640", "Medium", "B04"),
                    new CpPracticeProblem("p-l1-search-cses1623", "Apple Division", "CSES", "https://cses.fi/problemset/task/1623", "Easy", "")
                ),
                3, List.of("l0-arrays", "l0-complexity"),
                List.of("Design complete search solutions when constraints allow N^2 or N^3 checks", "Recognize when sorting enables faster lookup"),
                List.of("Scanning unsorted data with binary search", "Forgetting to return or break when searching for the first occurrence"),
                "Compare linear vs binary lookup thresholds and meet-in-the-middle intuition.", 3
            ),
            new CpTopic(
                "l1-prefix-sums", "1.5", "Prefix sums", CpLevel.LEVEL_1, "Beginner",
                "Precompute cumulative arrays so any contiguous subarray sum query answers in O(1) time.",
                List.of("1D prefix sum construction: pref[i] = pref[i-1] + a[i]", "1-based indexing trick to avoid i==0 boundary checks", "Subarray sum counts using prefix sums + frequency map", "Difference arrays for O(1) offline range increments and 2D prefix sums"),
                List.of(
                    new CpResource("r-l1-pref-usaco", "Introduction to Prefix Sums", "USACO Guide", "https://usaco.guide/silver/prefix-sums", ResourceType.GUIDE, "Beginner", "l1-prefix-sums",
                        "Covers 1D cumulative sums, subarray divisibility, and clean 1-indexed implementations."),
                    new CpResource("r-l1-pref-more", "More on Prefix Sums", "USACO Guide", "https://usaco.guide/silver/more-prefix-sums", ResourceType.GUIDE, "Intermediate", "l1-prefix-sums",
                        "Extends prefix sums to 2D grids and difference arrays.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-pref-b12", "Prefix Sum Queries (AQU B12)", "AQU Bench", "https://cses.fi/problemset/task/1646", "Medium", "B12"),
                    new CpPracticeProblem("p-l1-pref-cses1646", "Static Range Sum Queries", "CSES", "https://cses.fi/problemset/task/1646", "Easy", ""),
                    new CpPracticeProblem("p-l1-pref-cses1660", "Subarray Sums I", "CSES", "https://cses.fi/problemset/task/1660", "Medium", ""),
                    new CpPracticeProblem("p-l1-pref-cf816b", "Karen and Coffee", "Codeforces", "https://codeforces.com/problemset/problem/816/B", "CF 1400", "")
                ),
                4, List.of("l1-arrays-strings", "l0-complexity"),
                List.of("Answer Q static range sum queries in O(N + Q) using 64-bit prefix arrays", "Apply difference arrays to apply many range additions before reading final values"),
                List.of("Using 32-bit int for prefix sums when N * max(A_i) exceeds 2×10^9", "Mixing 0-based and 1-based indices in pref[r] - pref[l-1]"),
                "Study 2D difference arrays and prefix XOR for range XOR queries.", 0
            ),
            new CpTopic(
                "l1-two-pointers", "1.6", "Two pointers", CpLevel.LEVEL_1, "Beginner",
                "Advance two monotonic indices across an array in O(N) total steps instead of nested O(N^2) loops.",
                List.of("Opposite-end pointers on sorted arrays (2Sum / 3Sum)", "Same-direction monotonic pointers (left/right expansion)", "Merging sorted arrays cleanly in linear time", "Proving why neither pointer ever needs to move backward"),
                List.of(
                    new CpResource("r-l1-tp-usaco", "Two Pointers", "USACO Guide", "https://usaco.guide/silver/two-pointers", ResourceType.GUIDE, "Beginner", "l1-two-pointers",
                        "Classic opposite-end and same-direction two-pointer patterns with invariant proofs."),
                    new CpResource("r-l1-tp-edu", "Codeforces EDU: Two Pointers Method", "Codeforces EDU", "https://codeforces.com/edu/courses", ResourceType.COURSE, "Beginner", "l1-two-pointers",
                        "Structured video and step-by-step exercises on good segments and merging.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-tp-cses1640", "Sum of Two Values", "CSES", "https://cses.fi/problemset/task/1640", "Easy", ""),
                    new CpPracticeProblem("p-l1-tp-cf279b", "Books", "Codeforces", "https://codeforces.com/problemset/problem/279/B", "CF 1400", ""),
                    new CpPracticeProblem("p-l1-tp-cf1669f", "Eating Candies", "Codeforces", "https://codeforces.com/problemset/problem/1669/F", "CF 1100", ""),
                    new CpPracticeProblem("p-l1-tp-cf1133c", "Balanced Team", "Codeforces", "https://codeforces.com/problemset/problem/1133/C", "CF 1200", "")
                ),
                4, List.of("l1-sorting", "l1-arrays-strings"),
                List.of("Prove monotonicity before applying two pointers", "Solve 2-sum, 3-sum, and longest good-segment problems in linear/N log N time"),
                List.of("Using two pointers when negative elements break monotonicity of subarray sums", "Forgetting to preserve original indices before sorting"),
                "Combine two pointers with sorting and frequency maps for K-distinct constraints.", 1
            ),
            new CpTopic(
                "l1-sliding-window", "1.7", "Sliding window", CpLevel.LEVEL_1, "Beginner",
                "Maintain dynamic window aggregates (sums, counts, distinct items, extrema) as a contiguous interval slides across an array.",
                List.of("Fixed-length vs variable-length sliding windows", "Adding incoming element and removing outgoing element in O(1)", "Maintaining distinct-element counts inside a window", "Monotonic deque preview for O(N) sliding window minimum/maximum"),
                List.of(
                    new CpResource("r-l1-sw-usaco", "Sliding Window", "USACO Guide", "https://usaco.guide/gold/sliding-window", ResourceType.GUIDE, "Intermediate", "l1-sliding-window",
                        "Covers fixed-size windows, two-pointer variable windows, and deque-based window extrema."),
                    new CpResource("r-l1-sw-cpalgo", "Minimum Queue / Sliding Minimum", "CP-Algorithms", "https://cp-algorithms.com/data_structures/stack_queue_modification.html", ResourceType.ARTICLE, "Intermediate", "l1-sliding-window",
                        "Shows how a monotonic queue maintains window minimums in amortized O(1) per slide.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-sw-cses1141", "Playlist", "CSES", "https://cses.fi/problemset/task/1141", "Medium", ""),
                    new CpPracticeProblem("p-l1-sw-cses3220", "Sliding Window Sum", "CSES", "https://cses.fi/problemset/task/3220", "Easy", ""),
                    new CpPracticeProblem("p-l1-sw-cses3221", "Sliding Window Minimum", "CSES", "https://cses.fi/problemset/task/3221", "Medium", ""),
                    new CpPracticeProblem("p-l1-sw-cf1692e", "Binary Deque", "Codeforces", "https://codeforces.com/problemset/problem/1692/E", "CF 1200", "")
                ),
                4, List.of("l1-two-pointers"),
                List.of("Solve fixed and variable contiguous window problems in O(N)", "Maintain frequency maps accurately as elements enter and leave the window"),
                List.of("Leaving zero-count keys inside a map when checking map.size() for distinct elements", "Updating the answer before shrinking an invalid window"),
                "Explore two-heap and ordered-set sliding window medians.", 2
            ),
            new CpTopic(
                "l1-basic-math", "1.8", "Basic mathematics", CpLevel.LEVEL_1, "Beginner",
                "Master GCD, LCM, trial-division primality, base conversions, and arithmetic progressions used across beginner CP.",
                List.of("Euclidean algorithm for GCD and overflow-safe LCM: a / gcd(a, b) * b", "O(sqrt(N)) primality testing and divisor enumeration", "Arithmetic/geometric sum formulas and floor/ceil division", "Base representations (decimal to binary, digit decomposition)"),
                List.of(
                    new CpResource("r-l1-math-euclid", "Euclidean Algorithm for GCD", "CP-Algorithms", "https://cp-algorithms.com/algebra/euclid-algorithm.html", ResourceType.ARTICLE, "Beginner", "l1-basic-math",
                        "Derives gcd(a, b) = gcd(b, a mod b) in O(log min(a, b)) along with lcm."),
                    new CpResource("r-l1-math-div", "Number of Divisors / Sum of Divisors", "CP-Algorithms", "https://cp-algorithms.com/algebra/divisors.html", ResourceType.ARTICLE, "Beginner", "l1-basic-math",
                        "Explains factor pairing up to sqrt(N) and divisor formulas.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-math-a07", "Greatest Common Divisor (AQU A07)", "AQU Bench", "https://cses.fi/problemset/task/1713", "Easy", "A07"),
                    new CpPracticeProblem("p-l1-math-a16", "Decimal to Binary (AQU A16)", "AQU Bench", "https://cses.fi/problemset/task/1617", "Easy", "A16"),
                    new CpPracticeProblem("p-l1-math-cf1475a", "Odd Divisor", "Codeforces", "https://codeforces.com/problemset/problem/1475/A", "CF 900", ""),
                    new CpPracticeProblem("p-l1-math-cf1490c", "Sum of Cubes", "Codeforces", "https://codeforces.com/problemset/problem/1490/C", "CF 1100", "")
                ),
                4, List.of("l0-loops", "l0-functions", "l0-complexity"),
                List.of("Compute GCD/LCM without overflow and enumerate divisors in O(sqrt(N))", "Compute ceiling integer division (a + b - 1) / b cleanly without floating point"),
                List.of("Computing (a * b) / gcd(a, b) before dividing, causing 64-bit overflow", "Using Math.sqrt(N) repeatedly inside loop headers or mishandling N = 1 as prime"),
                "Preview Sieve of Eratosthenes before moving to Level 4 Number Theory.", 3
            ),
            new CpTopic(
                "l1-basic-recursion", "1.9", "Basic recursion", CpLevel.LEVEL_1, "Beginner",
                "Formulate self-similar solutions with base cases, recursive transitions, and call-stack awareness.",
                List.of("Base case + recursive step inductive structure", "Call stack frames and maximum recursion depth", "Divide-and-conquer thinking (Tower of Hanoi, merge sort)", "Recursive tree traversal intuition"),
                List.of(
                    new CpResource("r-l1-rec-usaco", "Complete Search with Recursion", "USACO Guide", "https://usaco.guide/bronze/complete-rec", ResourceType.GUIDE, "Beginner", "l1-basic-recursion",
                        "Teaches subset generation and permutation recursion for small N."),
                    new CpResource("r-l1-rec-cses", "Recursive Algorithms (CSES Handbook Ch. 5)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Beginner", "l1-basic-recursion",
                        "Walks through generating subsets, permutations, and recursive decompositions.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-rec-cses2165", "Tower of Hanoi", "CSES", "https://cses.fi/problemset/task/2165", "Easy", ""),
                    new CpPracticeProblem("p-l1-rec-cses1622", "Creating Strings", "CSES", "https://cses.fi/problemset/task/1622", "Easy", ""),
                    new CpPracticeProblem("p-l1-rec-cf1385d", "a-Good String", "Codeforces", "https://codeforces.com/problemset/problem/1385/D", "CF 1300", "")
                ),
                3, List.of("l0-functions", "l1-problem-solving"),
                List.of("Trace recursion trees and verify termination via strictly shrinking parameters", "Estimate recursive time complexity from branching factor and depth"),
                List.of("Missing or unreachable base cases causing StackOverflowError", "Recomputing overlapping subproblems exponentially without memoization"),
                "Compare recursive stack frames with iterative stack simulation.", 0
            ),
            new CpTopic(
                "l1-basic-ds", "1.10", "Basic data structures", CpLevel.LEVEL_1, "Beginner",
                "Choose between dynamic arrays, pairs/tuples, simple sets, and lookup tables to match problem operations.",
                List.of("Time/space tradeoffs across arrays, dynamic lists, sets, and maps", "Storing structured records (pairs/edges/events)", "Lookup by value vs lookup by index", "Amortized resizing and iterator invalidation basics"),
                List.of(
                    new CpResource("r-l1-ds-usaco", "Introduction to Data Structures", "USACO Guide", "https://usaco.guide/bronze/intro-ds", ResourceType.GUIDE, "Beginner", "l1-basic-ds",
                        "Introduces dynamic arrays, pairs, tuples, and choosing the right container."),
                    new CpResource("r-l1-ds-sets", "Introduction to Sets & Maps", "USACO Guide", "https://usaco.guide/bronze/intro-sets", ResourceType.GUIDE, "Beginner", "l1-basic-ds",
                        "Explains when sets and maps eliminate sorting or quadratic scanning.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-ds-b03", "Second Largest Distinct (AQU B03)", "AQU Bench", "https://cses.fi/problemset/task/1621", "Medium", "B03"),
                    new CpPracticeProblem("p-l1-ds-b09", "Pair Sum Count (AQU B09)", "AQU Bench", "https://cses.fi/problemset/task/1640", "Medium", "B09"),
                    new CpPracticeProblem("p-l1-ds-cf4c", "Registration System", "Codeforces", "https://codeforces.com/problemset/problem/4/C", "CF 1300", "")
                ),
                3, List.of("l1-arrays-strings", "l1-sorting"),
                List.of("Pick appropriate standard library containers for insertions, deletions, and lookups", "Model multi-field problem entities cleanly using records or structs"),
                List.of("Using linear List.contains() inside a loop, turning an O(N) solution into O(N^2)", "Modifying a collection while iterating over it without an iterator"),
                "Inspect underlying memory layout differences between contiguous vectors and node-based structures.", 1
            ),
            new CpTopic(
                "l1-greedy-fundamentals", "1.11", "Greedy fundamentals", CpLevel.LEVEL_1, "Beginner",
                "Make locally optimal choices—such as sorting by cost or deadline—and sanity-check when greedy succeeds vs fails.",
                List.of("Sorting before making sequential local decisions", "Counterexample hunting to test greedy hypotheses", "Exchange argument intuition on simple tasks", "Recognizing classic traps where DP is required instead (e.g., arbitrary coin denominations)"),
                List.of(
                    new CpResource("r-l1-gr-usaco", "Introduction to Greedy Algorithms", "USACO Guide", "https://usaco.guide/bronze/intro-greedy", ResourceType.GUIDE, "Beginner", "l1-greedy-fundamentals",
                        "Covers sorting-based greedy strategies and testing greedy assumptions with small cases."),
                    new CpResource("r-l1-gr-cses", "Greedy Algorithms (CSES Handbook Ch. 6)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Beginner", "l1-greedy-fundamentals",
                        "Introduces coin greedy limitations, scheduling, and minimizing sum of differences.")
                ),
                List.of(
                    new CpPracticeProblem("p-l1-gr-cses1090", "Ferris Wheel", "CSES", "https://cses.fi/problemset/task/1090", "Easy", ""),
                    new CpPracticeProblem("p-l1-gr-cses1074", "Stick Lengths", "CSES", "https://cses.fi/problemset/task/1074", "Medium", ""),
                    new CpPracticeProblem("p-l1-gr-cf160a", "Twins", "Codeforces", "https://codeforces.com/problemset/problem/160/A", "CF 900", "")
                ),
                3, List.of("l1-sorting", "l1-problem-solving"),
                List.of("Apply sorting-first greedy heuristics and test them against counterexamples", "Identify when median or sorting minimizes total cost"),
                List.of("Assuming greedy works without checking small counterexamples (like coin change [1, 3, 4] for target 6)", "Choosing the wrong sorting key when two attributes interact"),
                "Learn formal exchange-argument proofs in Level 2 Greedy Algorithms.", 2
            )
        );
    }
}
