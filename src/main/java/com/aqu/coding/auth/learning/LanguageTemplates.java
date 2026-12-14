package com.aqu.coding.auth.learning;

import java.util.Objects;

/** New editable source for each supported language. Java templates remain author-configurable. */
public final class LanguageTemplates {
    private LanguageTemplates() {}
    public static String starter(CodingProblem problem, ProgrammingLanguage language) {
        Objects.requireNonNull(problem);
        return switch (Objects.requireNonNull(language)) {
            case JAVA -> problem.starterCode();
            case CPP -> "#include <bits/stdc++.h>\nusing namespace std;\n\nint main() {\n    ios::sync_with_stdio(false);\n    cin.tie(nullptr);\n    // Read input from cin and print the answer to cout.\n    return 0;\n}\n";
            case PYTHON -> "import sys\n\ndef solve():\n    # Read input from sys.stdin and print the answer.\n    pass\n\nif __name__ == \"__main__\":\n    solve()\n";
        };
    }
}
