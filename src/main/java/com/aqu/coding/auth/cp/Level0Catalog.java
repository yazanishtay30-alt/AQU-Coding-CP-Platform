package com.aqu.coding.auth.cp;

import java.util.List;

/** Level 0 — Programming Foundations (9 modules). */
final class Level0Catalog {
    private Level0Catalog() { }

    static List<CpTopic> topics() {
        return List.of(
            new CpTopic(
                "l0-variables", "0.1", "Variables and data types", CpLevel.LEVEL_0, "Foundational",
                "Represent numbers, characters, and boolean values safely using appropriately sized integer and floating-point types.",
                List.of("Signed 32-bit vs 64-bit integer ranges (int vs long / long long)", "Integer overflow and explicit casting before multiplication", "Floating-point precision pitfalls (double vs exact integer math)", "Characters, ASCII arithmetic, and boolean expressions"),
                List.of(
                    new CpResource("r-l0-vars-usaco", "Data Types", "USACO Guide", "https://usaco.guide/general/data-types", ResourceType.GUIDE, "Beginner", "l0-variables",
                        "Covers standard primitive sizes, 64-bit overflow prevention, and precision limits in competitive programming."),
                    new CpResource("r-l0-vars-oracle", "Primitive Data Types", "Oracle Java Docs", "https://docs.oracle.com/javase/tutorial/java/nutsandbolts/datatypes.html", ResourceType.DOCUMENTATION, "Beginner", "l0-variables",
                        "Official reference for Java primitive ranges, default values, and literal syntax."),
                    new CpResource("r-l0-vars-cpp", "Fundamental Types", "cppreference", "https://en.cppreference.com/w/cpp/language/types", ResourceType.DOCUMENTATION, "Beginner", "l0-variables",
                        "Reference for fixed-width and fundamental integer and floating-point types in C++.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-vars-a01", "Sum of Two Numbers (AQU A01)", "AQU Bench", "https://cses.fi/problemset/task/1068", "Easy", "A01"),
                    new CpPracticeProblem("p-l0-vars-r2", "R2", "Kattis", "https://open.kattis.com/problems/r2", "Easy", ""),
                    new CpPracticeProblem("p-l0-vars-cf4a", "Watermelon", "Codeforces", "https://codeforces.com/problemset/problem/4/A", "CF 800", "")
                ),
                3, List.of(),
                List.of("Select 64-bit integers whenever intermediate sums or products can exceed 2×10^9", "Avoid floating-point rounding bugs when exact integer division or modulo suffices"),
                List.of("Multiplying two 32-bit ints before assigning to a 64-bit variable, causing silent overflow", "Using float/double to store large integer IDs or sums above 2^53"),
                "Compare arbitrary-precision types (Java BigInteger, Python int) against fixed-width 64-bit arithmetic in C++.", 0
            ),
            new CpTopic(
                "l0-io", "0.2", "Input/output", CpLevel.LEVEL_0, "Foundational",
                "Read formatted console input reliably and print exact whitespace-clean output fast enough for strict time limits.",
                List.of("Standard input (stdin) and standard output (stdout) streams", "Token-based reading vs line-based reading", "Fast buffered I/O (BufferedReader/StringTokenizer, cin.tie(nullptr), sys.stdin)", "Exact output formatting without stray prompts or trailing whitespace"),
                List.of(
                    new CpResource("r-l0-io-usaco", "Input & Output", "USACO Guide", "https://usaco.guide/general/input-output", ResourceType.GUIDE, "Beginner", "l0-io",
                        "Explains standard I/O habits for contest judges, formatting rules, and common reading patterns."),
                    new CpResource("r-l0-io-fast", "Fast Input & Output", "USACO Guide", "https://usaco.guide/general/fast-io", ResourceType.GUIDE, "Beginner", "l0-io",
                        "Shows how to speed up I/O with BufferedReader or untied C++ streams to avoid TLE on large inputs.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-io-hello", "Hello World!", "Kattis", "https://open.kattis.com/problems/hello", "Easy", ""),
                    new CpPracticeProblem("p-l0-io-cses1068", "Weird Algorithm", "CSES", "https://cses.fi/problemset/task/1068", "Easy", ""),
                    new CpPracticeProblem("p-l0-io-cf71a", "Way Too Long Words", "Codeforces", "https://codeforces.com/problemset/problem/71/A", "CF 800", "")
                ),
                3, List.of("l0-variables"),
                List.of("Parse single-line and multi-line competitive programming test cases cleanly", "Switch to fast I/O when input exceeds 10^5 integers"),
                List.of("Mixing nextInt() and nextLine() in Java without consuming the trailing newline", "Printing interactive prompt strings like 'Enter N:' which causes Wrong Answer on automated judges"),
                "Practice EOF-terminated input loops and fast output buffering using StringBuilder or PrintWriter.", 1
            ),
            new CpTopic(
                "l0-conditions", "0.3", "Conditions", CpLevel.LEVEL_0, "Foundational",
                "Branch program execution using relational operators, compound boolean logic, and mutually exclusive if/else chains.",
                List.of("Comparison operators and boolean short-circuiting (&&, ||, !)", "Exclusive if / else-if / else chains vs independent if statements", "Boundary case handling (zero, negative numbers, ties)", "Modulo checks for parity and divisibility"),
                List.of(
                    new CpResource("r-l0-cond-oracle", "Control Flow Statements", "Oracle Java Docs", "https://docs.oracle.com/javase/tutorial/java/nutsandbolts/flow.html", ResourceType.DOCUMENTATION, "Beginner", "l0-conditions",
                        "Official walkthrough of if-then-else, switch branching, and conditional flow control."),
                    new CpResource("r-l0-cond-py", "More Control Flow Tools", "Python Docs", "https://docs.python.org/3/tutorial/controlflow.html", ResourceType.DOCUMENTATION, "Beginner", "l0-conditions",
                        "Covers if/elif/else statements, truthiness, and loop control syntax in Python 3.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-cond-a03", "Even or Odd (AQU A03)", "AQU Bench", "https://open.kattis.com/problems/quadrant", "Easy", "A03"),
                    new CpPracticeProblem("p-l0-cond-a02", "Maximum of Three (AQU A02)", "AQU Bench", "https://open.kattis.com/problems/twostones", "Easy", "A02"),
                    new CpPracticeProblem("p-l0-cond-quadrant", "Quadrant Selection", "Kattis", "https://open.kattis.com/problems/quadrant", "Easy", "")
                ),
                3, List.of("l0-variables", "l0-io"),
                List.of("Translate multi-rule problem constraints into clean, non-overlapping branches", "Verify edge cases such as negative parity and equal values"),
                List.of("Using assignment (=) instead of equality (==) in C++, or comparing strings with == in Java", "Assuming (-7) % 2 == 1 in Java/C++ where negative remainders keep the dividend's sign"),
                "Study ternary expressions and branchless min/max idioms for concise implementation.", 0
            ),
            new CpTopic(
                "l0-loops", "0.4", "Loops", CpLevel.LEVEL_0, "Foundational",
                "Iterate cleanly over sequences, ranges, and test cases using for, while, break, and continue constructs.",
                List.of("Counting loops (0-based vs 1-based bounds)", "Condition-driven while loops and digit extraction", "Nested loops for grids and pair enumeration", "Early exit with break and skipping iterations with continue"),
                List.of(
                    new CpResource("r-l0-loops-oracle", "The for and while Statements", "Oracle Java Docs", "https://docs.oracle.com/javase/tutorial/java/nutsandbolts/flow.html", ResourceType.DOCUMENTATION, "Beginner", "l0-loops",
                        "Reference on while, do-while, and indexed/enhanced for loops with loop termination semantics."),
                    new CpResource("r-l0-loops-cses", "Competitive Programmer's Handbook (Ch. 1-2)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Beginner", "l0-loops",
                        "Introduces iterative implementation patterns, code templates, and loop efficiency in contests.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-loops-a04", "Factorial (AQU A04)", "AQU Bench", "https://open.kattis.com/problems/fizzbuzz", "Easy", "A04"),
                    new CpPracticeProblem("p-l0-loops-a06", "Sum of Digits (AQU A06)", "AQU Bench", "https://codeforces.com/problemset/problem/977/A", "Easy", "A06"),
                    new CpPracticeProblem("p-l0-loops-fizz", "FizzBuzz", "Kattis", "https://open.kattis.com/problems/fizzbuzz", "Easy", ""),
                    new CpPracticeProblem("p-l0-loops-cf231a", "Team", "Codeforces", "https://codeforces.com/problemset/problem/231/A", "CF 800", "")
                ),
                4, List.of("l0-conditions"),
                List.of("Write bug-free loops without off-by-one boundary errors", "Process multi-test-case problems and accumulate running sums or maxima"),
                List.of("Forgetting to reset accumulator variables inside an outer test-case loop", "Creating accidental infinite loops by failing to update the loop variable on a continue branch"),
                "Practice simulating state machines inside a single while loop as in Collatz sequences.", 1
            ),
            new CpTopic(
                "l0-functions", "0.5", "Functions", CpLevel.LEVEL_0, "Foundational",
                "Decompose solutions into modular, reusable helper functions with clear parameters, return values, and scope.",
                List.of("Function signatures, return types, and early returns", "Pass-by-value vs reference semantics across Java, C++, and Python", "Local vs global variable lifetime and avoiding hidden side effects", "Helper predicates like isPrime(n) or isValid(x)"),
                List.of(
                    new CpResource("r-l0-fn-oracle", "Defining Methods", "Oracle Java Docs", "https://docs.oracle.com/javase/tutorial/java/javaOO/methods.html", ResourceType.DOCUMENTATION, "Beginner", "l0-functions",
                        "Explains method signatures, parameter passing, and return semantics."),
                    new CpResource("r-l0-fn-usaco", "Lambda Functions & Helpers", "USACO Guide", "https://usaco.guide/general/lambda-funcs", ResourceType.GUIDE, "Beginner", "l0-functions",
                        "Shows clean helper functions and inline lambdas used in competitive programming.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-fn-a05", "Fibonacci Number (AQU A05)", "AQU Bench", "https://cses.fi/problemset/task/1083", "Easy", "A05"),
                    new CpPracticeProblem("p-l0-fn-cf546a", "Soldier and Bananas", "Codeforces", "https://codeforces.com/problemset/problem/546/A", "CF 800", ""),
                    new CpPracticeProblem("p-l0-fn-cf791a", "Bear and Big Brother", "Codeforces", "https://codeforces.com/problemset/problem/791/A", "CF 800", "")
                ),
                3, List.of("l0-conditions"),
                List.of("Break complex multi-step problems into small, testable helper functions", "Use early returns to eliminate deeply nested conditional blocks"),
                List.of("Copying massive arrays or vectors by value inside a tight loop in C++, degrading O(N) to O(N^2)", "Shadowing a global variable name with a local parameter"),
                "Learn comparator lambdas for custom sorting rules.", 2
            ),
            new CpTopic(
                "l0-arrays", "0.6", "Arrays", CpLevel.LEVEL_0, "Foundational",
                "Store, index, traverse, and transform contiguous fixed-size and dynamic sequences (arrays / vector / ArrayList).",
                List.of("0-based indexing and bounds safety", "Dynamic arrays (C++ std::vector, Java ArrayList, Python list)", "Frequency / counting arrays for bounded value ranges", "2D grids and row-major traversal"),
                List.of(
                    new CpResource("r-l0-arr-oracle", "Arrays Tutorial", "Oracle Java Docs", "https://docs.oracle.com/javase/tutorial/java/nutsandbolts/arrays.html", ResourceType.DOCUMENTATION, "Beginner", "l0-arrays",
                        "Covers declaration, allocation, indexing, and copying of 1D and 2D arrays."),
                    new CpResource("r-l0-arr-cpp", "std::vector Reference", "cppreference", "https://en.cppreference.com/w/cpp/container/vector", ResourceType.DOCUMENTATION, "Beginner", "l0-arrays",
                        "Complete specification of dynamic contiguous arrays, sizing, and amortized O(1) push_back.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-arr-a09", "Array Sum (AQU A09)", "AQU Bench", "https://cses.fi/problemset/task/1083", "Easy", "A09"),
                    new CpPracticeProblem("p-l0-arr-a10", "Array Maximum (AQU A10)", "AQU Bench", "https://cses.fi/problemset/task/1094", "Easy", "A10"),
                    new CpPracticeProblem("p-l0-arr-b11", "Matrix Trace (AQU B11)", "AQU Bench", "https://codeforces.com/problemset/problem/263/A", "Medium", "B11"),
                    new CpPracticeProblem("p-l0-arr-cses1094", "Increasing Array", "CSES", "https://cses.fi/problemset/task/1094", "Easy", "")
                ),
                4, List.of("l0-loops"),
                List.of("Traverse 1D and 2D arrays cleanly without ArrayIndexOutOfBoundsException", "Maintain frequency counts and in-place transformations"),
                List.of("Accessing index i+1 or i-1 without checking 0 and N-1 boundaries", "Allocating huge arrays inside recursive calls or exceeding stack size with large local C arrays"),
                "Explore circular indexing using (i + k) % n for rotations.", 0
            ),
            new CpTopic(
                "l0-strings", "0.7", "Strings", CpLevel.LEVEL_0, "Foundational",
                "Manipulate character sequences, compare substrings, check palindromes, and avoid quadratic concatenation traps.",
                List.of("Immutable vs mutable strings (Java String/StringBuilder vs C++ std::string)", "Character arithmetic ('c' - 'a') and case conversion", "Substrings, reversals, and palindrome checks", "Lexicographical comparison rules"),
                List.of(
                    new CpResource("r-l0-str-oracle", "Strings in Java", "Oracle Java Docs", "https://docs.oracle.com/javase/tutorial/java/data/strings.html", ResourceType.DOCUMENTATION, "Beginner", "l0-strings",
                        "Official guide to String methods, immutability, and StringBuilder performance."),
                    new CpResource("r-l0-str-py", "An Informal Introduction to Python (Strings)", "Python Docs", "https://docs.python.org/3/tutorial/introduction.html", ResourceType.DOCUMENTATION, "Beginner", "l0-strings",
                        "Covers string indexing, slicing, and immutability in Python 3.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-str-a13", "Reverse a Word (AQU A13)", "AQU Bench", "https://cses.fi/problemset/task/1069", "Easy", "A13"),
                    new CpPracticeProblem("p-l0-str-a15", "Palindrome Word (AQU A15)", "AQU Bench", "https://codeforces.com/problemset/problem/112/A", "Easy", "A15"),
                    new CpPracticeProblem("p-l0-str-cses1069", "Repetitions", "CSES", "https://cses.fi/problemset/task/1069", "Easy", ""),
                    new CpPracticeProblem("p-l0-str-cf118a", "String Task", "Codeforces", "https://codeforces.com/problemset/problem/118/A", "CF 1000", "")
                ),
                4, List.of("l0-arrays"),
                List.of("Build long output strings in O(N) time using mutable buffers", "Perform character frequency counting with a 26-element array"),
                List.of("Concatenating strings in a loop in Java or Python (s += ch), causing O(N^2) TLE", "Using == instead of .equals() when comparing Java Strings"),
                "Examine ASCII encodings and character digit conversion ('0'..'9').", 1
            ),
            new CpTopic(
                "l0-debugging", "0.8", "Basic debugging", CpLevel.LEVEL_0, "Foundational",
                "Diagnose Wrong Answer, Runtime Error, and Time Limit Exceeded systematically using trace assertions and small stress cases.",
                List.of("Distinguishing WA, RE, TLE, MLE, and CE verdicts", "Reading stack traces, boundary assertions, and small hand-traced examples", "Writing brute-force checkers to stress-test tricky edge cases", "Checking integer overflow, uninitialized arrays, and off-by-one errors"),
                List.of(
                    new CpResource("r-l0-dbg-usaco", "Basic Debugging", "USACO Guide", "https://usaco.guide/general/basic-debugging", ResourceType.GUIDE, "Beginner", "l0-debugging",
                        "Practical workflow for isolating bugs via print tracing, assertions, and minimal failing inputs."),
                    new CpResource("r-l0-dbg-check", "Debugging Checklist", "USACO Guide", "https://usaco.guide/general/debugging-checklist", ResourceType.GUIDE, "Beginner", "l0-debugging",
                        "Structured checklist covering every frequent contest bug from bounds to overflow."),
                    new CpResource("r-l0-dbg-pdb", "The Python Debugger (pdb)", "Python Docs", "https://docs.python.org/3/library/pdb.html", ResourceType.DOCUMENTATION, "Beginner", "l0-debugging",
                        "Official documentation for interactive stepping and inspecting variables in Python.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-dbg-cf1512a", "Spy Detected!", "Codeforces", "https://codeforces.com/problemset/problem/1512/A", "CF 800", ""),
                    new CpPracticeProblem("p-l0-dbg-cf69a", "Young Physicist", "Codeforces", "https://codeforces.com/problemset/problem/69/A", "CF 1000", ""),
                    new CpPracticeProblem("p-l0-dbg-cf1352a", "Sum of Round Numbers", "Codeforces", "https://codeforces.com/problemset/problem/1352/A", "CF 800", "")
                ),
                3, List.of("l0-loops", "l0-functions"),
                List.of("Isolate failing inputs within minutes instead of guessing blindly", "Verify solutions against constraints (N=1, max N, negative values, duplicates)"),
                List.of("Testing only the sample cases without testing N=1 or maximum constraint bounds", "Leaving debug prints on stdout when submitting"),
                "Learn randomized stress testing: compare a fast algorithm against an O(N^2) brute-force generator on thousands of tiny inputs.", 2
            ),
            new CpTopic(
                "l0-complexity", "0.9", "Time and space complexity", CpLevel.LEVEL_0, "Foundational",
                "Predict whether an algorithm passes within 1–2 seconds and 256 MB before writing a single line of code.",
                List.of("Big-O asymptotic notation and dominant-term analysis", "Operations-per-second rule of thumb (~10^8 simple ops/sec in C++, ~3×10^7 in Java)", "Mapping constraints N to target complexity (N <= 20 -> 2^N, N <= 5000 -> N^2, N <= 10^5 -> N log N)", "Memory limits: estimating MB usage of 1D/2D arrays"),
                List.of(
                    new CpResource("r-l0-comp-usaco", "Time Complexity", "USACO Guide", "https://usaco.guide/bronze/time-comp", ResourceType.GUIDE, "Beginner", "l0-complexity",
                        "Teaches Big-O rules, constraint-to-complexity tables, and common hidden complexity traps."),
                    new CpResource("r-l0-comp-cses", "Time Complexity (CSES Handbook Ch. 2)", "CSES Book", "https://cses.fi/book/book.pdf", ResourceType.BOOK_CHAPTER, "Beginner", "l0-complexity",
                        "Rigorous breakdown of loop analysis, recursion trees, and practical judge execution bounds.")
                ),
                List.of(
                    new CpPracticeProblem("p-l0-comp-cses1083", "Missing Number", "CSES", "https://cses.fi/problemset/task/1083", "Easy", ""),
                    new CpPracticeProblem("p-l0-comp-cf263a", "Beautiful Matrix", "Codeforces", "https://codeforces.com/problemset/problem/263/A", "CF 800", ""),
                    new CpPracticeProblem("p-l0-comp-a08", "Prime or Composite (AQU A08)", "AQU Bench", "https://cses.fi/problemset/task/1083", "Easy", "A08")
                ),
                3, List.of("l0-loops", "l0-arrays"),
                List.of("Read N <= 2×10^5 in a problem statement and immediately rule out O(N^2)", "Calculate memory footprint in megabytes before allocating 2D DP tables"),
                List.of("Ignoring hidden O(N) work inside loops such as string concatenation or array slicing", "Assuming nested loops always mean O(N^2) when inner work is amortized (or vice versa)"),
                "Understand amortized O(1) analysis for dynamic arrays and monotonic stacks.", 3
            )
        );
    }
}
