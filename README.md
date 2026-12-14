# AQU Coding — Complete Java / C++ / Python Programming Platform

**A complete, offline-first Java 21 / Swing desktop application for Al-Quds University with Java 21, C++17 and Python 3 coding challenges.**

This is the integrated project: **authentication + real coding challenges + editor + automatic judge + progress + history + coach studio + administrator controls**, designed using the supplied AQU Coding logo. It contains **36 ready-to-solve language-independent problems** and **161 public/hidden test cases**. No unfinished placeholder features are used for the learning system.

## Open the entire project in Apache NetBeans

1. Install **JDK 21 or later** (a full JDK, not just a JRE). Check `java -version` and `javac -version`. For C++17 and Python 3 execution, also install the respective toolchains (details below).
2. Extract `AQU-Coding-CP-Three-Fixes-NetBeans.zip` using **Extract All**.
3. In NetBeans, choose **File → Open Project**.
4. Open the **`AQU-Coding-Platform` folder**, which contains **`pom.xml`**. **Do not** select `src`, `com`, `App.java`, or the ZIP itself.
5. Allow NetBeans / Maven to load the project; if needed, set your project's Java Platform to JDK 21.
6. Press **F6 (Run Project)**. The main class is `com.aqu.coding.auth.App`.
7. Register a **Student / User** (no passcode), sign in, then click **Problems** to see and solve all 36 challenges.

This is a **different complete project** from the older authentication-only version. You may close the old NetBeans project to avoid opening the wrong application. **Existing locally registered accounts remain available** because the storage directory is intentionally unchanged.

### Run without NetBeans (Windows)

- Double-click **`run.bat`** after installing Java 21+.
- Or open a Command Prompt in the extracted directory and run:

```cmd
java -jar AQU-Coding-Platform.jar
```

If you change the source, rebuild using `build.bat`, or press F6 in NetBeans.

### Run without NetBeans (Linux/macOS)

```bash
bash build.sh
java -jar AQU-Coding-Platform.jar
```

## Targeted maintenance update

See `THREE_FIXES_REPORT.md` for the constraints, leaderboard and registration fixes, migration behavior, regression results and limitations. New UI captures are in `screenshots/fixes/`.

## What's actually implemented?

### Authentication and user profiles

- Attractive AQU Coding-branded welcome, role selection, registration and sign-in screens.
- **University ID + password** as primary credentials. No email anywhere in the authentication flow.
- **Student/User, Coach, Administrator** enums with live, service-layer role checks (not just hidden buttons).
- Proper confirmation/validation, duplicate-ID detection, no passcode field for students, required centralized privileged role passcodes.
- PBKDF2-HMAC-SHA256 password hashes with per-account random salts (210,000 iterations).
- Session invalidation on sign-out and protection against accessing screens/actions after sign-out.
- Upload, preview, change, confirm, remove photo; camera dialog with preview, capture, retake, confirm, close.
- Change password; administrator account directory and authenticated role changes (other users only).

### Real coding problem library

- **36 curated problems**: 16 Easy, 12 Medium, 8 Hard.
- **161 total test cases**, at least 2 visible examples and at least 2 hidden checks per built-in challenge.
- Topics: Basics, Conditions, Loops, Math, Arrays, Strings, Searching, Sorting, Stacks, Matrices, Dynamic Programming and Graphs.
- Search by name/topic/ID, filter by topic/difficulty, see completion status and XP.
- A compact problem page with statement, input/output description, explicit constraints, public examples, a large resizable editor and output console. The branded sidebar is hidden during authenticated work so the editor can use the full window.
- **Run Samples** compiles or interprets your chosen language and compares stdout to visible expected output.
- **Submit** compiles or interprets your Java 21, C++17 or Python 3 solution and evaluates all public and hidden tests. The judge handles acceptance, wrong answer, compile error, runtime error, timeout and excessive output.
- Child processes for all three languages with 3-second per-test timeouts and a 48KB output cap (plus a limited Java heap; no OS-level memory isolation for C++/Python).
- All judging runs in a `SwingWorker` so the app's UI stays responsive.
- Drafts autosave separately per student, problem and language; **Save Draft** saves explicitly. Saved on your computer.
- Full submission history with language, source code, verdict, tests passed, runtime and timestamp. Old Java submissions remain readable after storage migration.
- Unique solved problems and XP (Easy +10, Medium +30, Hard +70), plus a top-100 local leaderboard displaying registered student names, ranked by XP descending and then name alphabetically for ties.

### Coaches and administrators

- **Studio:** coaches create, update, publish and archive **their own** problems; administrators manage all problems.
- Required input constraints in the authoring form. Real tests authored from **input, expected output, and public/hidden flags**. Validated at least one public and one hidden case; 2–15 cases per challenge.
- Coaches can review code/submissions **only for challenges they own**. Administrators can review all.
- **Admin** tab provides the local account directory and role changes; only admins can change another account's role, and admins cannot demote themselves.
- Business-layer authorization continues to work even if someone tries to bypass the UI.

## How to solve a problem

1. Sign in as **Student / User** and click **Problems**.
2. Double-click a problem, or select its row and click **Open selected problem**.
3. Select **Java 21**, **C++17**, or **Python 3** in the language dropdown above the editor.
4. Write a complete console program that reads standard input and prints exactly the requested answer to standard output.
5. Click **Run Samples** for the visible examples. This does *not* save a submission.
6. Click **Submit** for all tests and a saved verdict. Return to **History** for the solution language and result.

The editor has a resizable problem/editor divider and a separate resizable editor/output divider. Your draft is automatically saved for each language separately. Switching languages restores that language's earlier draft; it never replaces the saved Java solution with a C++ or Python template.

- **Java 21:** `public class Main`, `System.in`, `System.out` (requires JDK 21+).
- **C++17:** `int main()`, `std::cin`, `std::cout` (requires `g++`).
- **Python 3:** plain Python script, `input()` or `sys.stdin`, `print()` (requires Python 3).

### Install C++ and Python on Windows (for NetBeans)

**Java is all you need to open the application.** The additional tools are only needed when you click Run/Submit in the corresponding language.

- **C++17:** install **MSYS2** from https://www.msys2.org/ and its MinGW-w64 GCC toolchain, or another standard MinGW-w64 `g++`. Add the folder containing `g++.exe` to your Windows PATH and confirm `g++ --version` in a new Command Prompt.
- **Python 3:** install Python 3 from https://www.python.org/downloads/windows/. Confirm `py -3 --version` (preferred on Windows) or `python --version` in a new Command Prompt.
- **Java 21:** install a full JDK 21+ and confirm both `java -version` and `javac -version`.

**Restart NetBeans after editing PATH**, otherwise the already-open application may not detect new compilers. Missing C++/Python toolchains produce an explanatory message in the editor results panel rather than a fake Accepted result.

Example solution for problem A01 (Sum of Two Numbers):

```java
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        long a = sc.nextLong(), b = sc.nextLong();
        System.out.println(a + b);
    }
}
```

This code should pass the public and hidden A01 tests.

## Data and persistence

Everything is local to the current Windows / macOS / Linux user profile:

| File / directory | Contains |
| --- | --- |
| `%USERPROFILE%\.aqu-coding-auth\accounts.bin` | Local accounts, password hashes, role and images |
| `%USERPROFILE%\.aqu-coding-auth\learning.bin` | Library, coach problems and submission history |
| `%USERPROFILE%\.aqu-coding-auth\drafts\` | One draft file per student ID / challenge |

On Linux/macOS, replace `%USERPROFILE%` with `~`. These are **separate from the project ZIP** so updates do not erase your work. The repositories use atomic file replacement and reject corrupt/unsupported database files rather than silently wiping them. **Do not delete this folder** if you want to preserve accounts and progress. Back it up before making major changes.

### Prototype passcodes

Configured **in one place**, `src/main/java/com/aqu/coding/auth/config/AuthConfig.java`:

- Administrator default **0000**
- Coach default **676767**

These are requested demonstration values, not safe production secrets. Override before running via `AQU_ADMIN_PASSCODE` and `AQU_COACH_PASSCODE` environment variables. Student/User accounts do not need a passcode; privileged registration validates the matching role code.

## Java application source layout

```text
src/main/java/com/aqu/coding/auth/
    App.java                 application entry point
    config/                  paths and prototype role passcodes
    model/                   UserAccount, Session, Role
    security/                validation, passcode logic, password hashing
    service/                 AuthService, SessionManager
    storage/                 atomic accounts repository
    media/                   image tools, pluggable FFmpeg camera provider
    learning/                challenge models, 36-problem seed catalog,
                             repositories, judge, learning service, drafts
    ui/                      authentication and complete learning UI,
                             photo/camera dialogs, design components
src/test/java/com/aqu/coding/auth/
    AuthServiceTest.java
    LearningPlatformTest.java
    MultiLanguageTest.java
    MultiLanguageUiTest.java
    CameraWorkflowTest.java
    EndToEndUiTest.java
    VisualSnapshotTest.java
```

There are **no** JavaFX dependencies, no third-party build dependencies, no SQL server and no remote API requirement. Only **Java** is used to implement the desktop UI, authentication and judge orchestration. C++ and Python programs authored by users run via the external `g++` compiler or Python interpreter; they are not Java source files in this repository. The university logo is an image asset. FFmpeg is optional for hardware camera capture.

## Full test suite (from source)

On Linux/macOS with `javac`:

```bash
bash test.sh             # authentication and learning/business/judge checks
bash test-ui.sh          # includes simulated camera and actual Swing navigation (display/Xvfb required)
```

On Windows:

```cmd
test.bat               
```

The Java test classes each have a `public static void main` so no extra test framework is needed. Visual screenshots from an actual Swing session are in `screenshots/`. See `TEST_REPORT.md` for verified results and limits.

## Camera requirements and limitations

- File upload works without external software.
- Physical camera capture uses the existing `CameraProvider` API backed by **FFmpeg** (`AQU_FFMPEG` may specify its full path), compatible with DirectShow, Video4Linux2 and AVFoundation when supported.
- The camera workflow was verified with an injectable simulated device; physical camera availability and permissions must be tested on the destination computer.

## Security boundaries — read this before sharing

**This is a fully functional LOCAL learning application, not an internet-hosted university coding judge.**

- The judge starts **arbitrary student-supplied Java code on the same computer**. JVM memory/time/output limits reduce accidental hangs, but **do not provide an operating-system security sandbox**. Student code can still attempt file/network/process access; C++ and Python have no OS-enforced memory limit in this prototype. **Only run code you trust on a trusted development machine**; do not accept unknown/untrusted remote submissions with this local judge. A production judge requires OS/container isolation on a separate server with no secrets or sensitive mounts.
- Built-in hidden test cases and local student records are stored on the client; a determined local user could inspect or manipulate them. Production grading must be server-side.
- Roles and fixed demonstration passcodes in a local binary can be bypassed by someone who controls the device. Production roles must be assigned by trusted university staff using server-issued privileges, with university SSO/identity verification.
- No real Al-Quds student directory, cross-device account sync, course enrollment, plagiarism detection, classroom announcements, official grades or cloud-hosted leaderboard is connected. These would require authenticated university backend services and are not claimed to exist.
- Local users should protect their OS accounts and back up `~/.aqu-coding-auth`. There is no cross-device cloud backup or password reset via email (the app intentionally contains no email authentication).


## Competitive Programming Learning Path (Levels 0–4)

Sign in as Student/User, open **CP Path** in the authenticated navigation, and select a waypoint.
This is a complete, navigable study system in the source ZIP, not an empty roadmap mockup:

- **68 study modules**: Foundations (9), Beginner CP (11), Intermediate CP (13), Advanced CP (17), Expert CP (18).
- **164 curated resource entries** and **241 recommended problem entries** with original-source links.
- Each module includes a concise explanation, core skills, prerequisites, outcomes, common mistakes,
  an optional advanced extension, a practice target, direct learning links, and direct problem links.
- The zoomable/scrollable roadmap shows prerequisite connections and branches. Click dependencies or successors
  to navigate; filter by level, topic name and status.
- Use each resource or problem checkbox to record personal progress, and choose a topic state:
  Not started → Learning → Practicing → Completed → Mastered.
- **What should I learn next?** considers prerequisite completion, current topics, difficulty,
  unsolved built-in judge submissions, and the learner's solved challenges. Suggestions include a reason.
- Progress is saved by University ID in the existing local AQU Coding user-data directory;
  completed internal judge challenges automatically contribute to related CP topic progress.
- Entries labeled **Solve in AQU** open a built-in problem. Their separate **Related practice** link
  intentionally leads to a *different*, topical external challenge, not a duplicate of the local prompt.

The learning content is authored as Java data under `src/main/java/com/aqu/coding/auth/cp/Level0Catalog.java`
through `Level4Catalog.java`. Add topics using `CpTopic` and `CpCatalog` without changing the study UI.
No external site content or copyrighted problem statements are copied into the application.
External links require an internet connection and websites may change without notice. The in-app
curriculum is usable offline except for opening third-party reading and practice pages.

For quality assurance, run `com.aqu.coding.auth.CpLearningPathTest`; it checks all modules,
resource/problem metadata, prerequisite graph integrity, progress persistence and recommendations.
Use `test.bat` or `test.sh` for the included automated suites. These checks validate URLs' syntax
and catalog consistency; they do not independently prove every third-party page remains live.
