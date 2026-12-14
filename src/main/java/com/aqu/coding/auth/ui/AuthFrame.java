package com.aqu.coding.auth.ui;

import com.aqu.coding.auth.config.AuthConfig;
import com.aqu.coding.auth.cp.*;
import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import java.awt.*;
import java.awt.event.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Navigation and presentation only; all authentication decisions belong to AuthService. */
public final class AuthFrame extends JFrame {
    private final AuthService auth;
    private final LearningService learning;
    private final DraftStore drafts;
    private final CpLearningService cpService;
    private final JPanel root = new JPanel(new BorderLayout());
    private final BrandPanel brand = new BrandPanel();
    private final UiKit.GradientBackground backdrop = new UiKit.GradientBackground();
    private final JPanel deck = new JPanel(new CardLayout());
    private final SignInPanel signIn;
    private JPanel currentRegistration;
    private JPanel currentDashboard;
    private boolean brandVisible = true;
    private String activeScreen = "welcome";
    private volatile long navigationEpoch;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy").withZone(ZoneId.systemDefault());

    public AuthFrame(AuthService auth) {
        this(auth, new LearningService(auth, new FileLearningRepository(AuthConfig.LEARNING_DATABASE_PATH), new JudgeRunner()),
                new DraftStore(AuthConfig.DRAFT_DIRECTORY));
    }

    public AuthFrame(AuthService auth, LearningService learning, DraftStore drafts) {
        this(auth, learning, drafts, new CpProgressStore(AuthConfig.CP_PROGRESS_DIRECTORY));
    }

    public AuthFrame(AuthService auth, LearningService learning, DraftStore drafts, CpProgressStore cpStore) {
        super("AQU Coding  •  Al-Quds University Coding Platform");
        this.auth = Objects.requireNonNull(auth);
        this.learning = Objects.requireNonNull(learning);
        this.drafts = Objects.requireNonNull(drafts);
        this.cpService = new CpLearningService(this.auth, this.learning, CpCatalog.defaultCatalog(), Objects.requireNonNull(cpStore));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 675));
        setSize(1280, 840);
        setLocationRelativeTo(null);
        root.setBackground(Theme.BG);
        root.add(brand, BorderLayout.WEST);
        backdrop.setLayout(new BorderLayout());
        deck.setOpaque(false);
        backdrop.add(deck, BorderLayout.CENTER);
        root.add(backdrop, BorderLayout.CENTER);
        setContentPane(root);
        signIn = new SignInPanel();
        deck.add(buildWelcome(), "welcome");
        deck.add(signIn, "signin");
        deck.add(buildRoles(), "roles");
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { updateLayout(); }
        });
        SwingUtilities.invokeLater(() -> { updateLayout(); go("welcome"); });
    }

    private void updateLayout() {
        boolean wantBrand = getWidth() >= 1050 && !"dashboard".equals(activeScreen);
        if (wantBrand != brandVisible) {
            if (wantBrand) root.add(brand, BorderLayout.WEST); else root.remove(brand);
            brandVisible = wantBrand;
            root.revalidate();
            root.repaint();
        }
    }

    private JPanel page(Component body) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(UiKit.scroll(UiKit.centered(body, 28)), BorderLayout.CENTER);
        return panel;
    }

    private void go(String name) {
        if (!"signin".equals(name)) navigationEpoch++;
        activeScreen = name;
        ((CardLayout) deck.getLayout()).show(deck, name);
        updateLayout();
        deck.revalidate();
        deck.repaint();
    }

    private void showWelcome() { go("welcome"); }
    private void showSignIn(String newId, String info) { signIn.setId(newId); signIn.setFeedback(info, false); go("signin"); }
    private void showRoles() { go("roles"); }

    private void showRegistration(Role role) {
        if (currentRegistration != null) deck.remove(currentRegistration);
        currentRegistration = new RegistrationPanel(role);
        deck.add(currentRegistration, "registration");
        go("registration");
    }

    private void showDashboard(Session session) {
        if (!auth.isActive(session)) { showWelcome(); return; }
        try { auth.requireUser(); }
        catch (RuntimeException e) { showSignIn("", "Please sign in again."); return; }
        if (currentDashboard != null) deck.remove(currentDashboard);
        currentDashboard = new DashboardPanel();
        deck.add(currentDashboard, "dashboard");
        go("dashboard");
    }

    private void signOut() {
        auth.signOut();
        signIn.clear();
        if (currentRegistration != null) { deck.remove(currentRegistration); currentRegistration = null; }
        if (currentDashboard != null) { deck.remove(currentDashboard); currentDashboard = null; }
        showWelcome();
    }

    private static JPanel column(int width) {
        JPanel p = new JPanel() {
            @Override protected void addImpl(Component child, Object constraints, int index) {
                if (child instanceof JComponent jc) jc.setAlignmentX(Component.LEFT_ALIGNMENT);
                super.addImpl(child, constraints, index);
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(width, 520));
        p.setMaximumSize(new Dimension(width, Integer.MAX_VALUE));
        return p;
    }

    private static void fillWidth(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }

    private static JLabel kicker(String s) { return UiKit.mono(s, 11, true, Theme.ACCENT); }
    private static JLabel errorLabel() { return UiKit.text(" ", 13, false, Theme.ERROR); }

    private static void error(JLabel label, Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null && (root instanceof java.util.concurrent.ExecutionException || root instanceof java.util.concurrent.CompletionException))
            root = root.getCause();
        String message = root.getMessage();
        label.setForeground(Theme.ERROR);
        label.setText("<html><div style='width:460px'>" + safe(message == null ? "An unexpected error occurred." : message) + "</div></html>");
    }

    private static String safe(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
    private static void info(JLabel label, String message) { label.setForeground(Theme.SUCCESS); label.setText("<html>" + safe(message) + "</html>"); }

    private JPanel buildWelcome() {
        JPanel c = column(540);
        c.setPreferredSize(new Dimension(540, 460));
        c.add(kicker("00  /  ACCOUNT ACCESS"));
        c.add(UiKit.space(18));
        c.add(UiKit.serif("Welcome to", 38, false, Theme.MUTED));
        c.add(UiKit.space(2));

        JLabel title = UiKit.serif("AQU Coding.", 44, true, Theme.INK);
        title.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.ACCENT));
        c.add(title);
        c.add(UiKit.space(22));

        JLabel desc = UiKit.html(
                "A focused programming bench for Al-Quds University students and coaches. Write solutions in Java, C++, or Python and run local tests directly on your machine.",
                15, Theme.MUTED);
        desc.setPreferredSize(new Dimension(520, 66));
        fillWidth(desc);
        c.add(desc);
        c.add(UiKit.space(28));

        JPanel actions = new JPanel(new GridLayout(1, 2, 14, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        UiKit.Button login = new UiKit.Button("Sign In     →", UiKit.Button.Style.PRIMARY);
        UiKit.Button create = new UiKit.Button("Create Account     +", UiKit.Button.Style.SECONDARY);
        login.setPreferredSize(new Dimension(240, 48));
        create.setPreferredSize(new Dimension(240, 48));
        login.addActionListener(e -> showSignIn("", ""));
        create.addActionListener(e -> showRoles());
        actions.add(login);
        actions.add(create);
        actions.setMaximumSize(new Dimension(540, 48));
        c.add(actions);

        c.add(UiKit.space(34));
        c.add(UiKit.separator());
        c.add(UiKit.space(20));

        // 3-column typographic spec ledger instead of generic pills
        JPanel specs = new JPanel(new GridLayout(1, 3, 18, 0));
        specs.setOpaque(false);
        specs.setAlignmentX(Component.LEFT_ALIGNMENT);
        specs.add(specCell("IDENTITY", "University ID"));
        specs.add(specCell("TOOLCHAINS", "Java · C++ · Python"));
        specs.add(specCell("STORAGE", "Local & Private"));
        specs.setMaximumSize(new Dimension(540, 46));
        c.add(specs);

        return page(c);
    }

    private static JPanel specCell(String label, String value) {
        JPanel p = UiKit.vertical(3);
        p.add(UiKit.mono(label, 10, true, Theme.SUBTLE));
        p.add(UiKit.space(3));
        p.add(UiKit.text(value, 13, true, Theme.INK));
        return p;
    }

    private final class SignInPanel extends JPanel {
        private final UiKit.Field id = new UiKit.Field("UNIVERSITY ID", "e.g. 202612345", false);
        private final UiKit.Field password = new UiKit.Field("PASSWORD", "Enter your password", true);
        private final JLabel feedback = errorLabel();
        private final UiKit.Button submit = new UiKit.Button("Sign In     →", UiKit.Button.Style.PRIMARY);

        SignInPanel() {
            setOpaque(false);
            setLayout(new BorderLayout());
            JPanel c = column(490);
            c.setPreferredSize(new Dimension(490, 470));

            UiKit.Button back = new UiKit.Button("←  Back", UiKit.Button.Style.SUBTLE);
            back.addActionListener(e -> showWelcome());
            c.add(back);
            c.add(UiKit.space(22));
            c.add(kicker("01  /  MEMBER ACCESS"));
            c.add(UiKit.space(8));
            c.add(UiKit.serif("Sign in to AQU", 34, true, Theme.INK));
            c.add(UiKit.space(6));
            c.add(UiKit.text("Enter your University ID and password to open your local bench.", 14, false, Theme.MUTED));
            c.add(UiKit.space(26));

            fillWidth(id);
            fillWidth(password);
            c.add(id);
            c.add(UiKit.space(14));
            c.add(password);
            c.add(UiKit.space(10));
            feedback.setPreferredSize(new Dimension(490, 44));
            c.add(feedback);
            c.add(UiKit.space(6));

            submit.setPreferredSize(new Dimension(490, 48));
            fillWidth(submit);
            c.add(submit);
            c.add(UiKit.space(18));
            c.add(UiKit.separator());
            c.add(UiKit.space(12));

            UiKit.Button register = new UiKit.Button("New here? Create an account", UiKit.Button.Style.SUBTLE);
            register.addActionListener(e -> showRoles());
            c.add(register);

            submit.addActionListener(e -> doSignIn());
            password.onEnter(this::doSignIn);
            id.onEnter(() -> password.focus());
            add(UiKit.scroll(UiKit.centered(c, 28)), BorderLayout.CENTER);
        }

        void setId(String value) { id.input().setText(value == null ? "" : value); password.clear(); }
        void clear() { setId(""); feedback.setText(" "); }
        void setFeedback(String message, boolean isError) {
            feedback.setForeground(isError ? Theme.ERROR : Theme.SUCCESS);
            feedback.setText(message == null || message.isBlank() ? " " : message);
        }

        private void doSignIn() {
            if (!submit.isEnabled()) return;
            String universityId = id.getText();
            char[] entered = password.getPassword();
            long attemptEpoch = navigationEpoch;
            submit.setEnabled(false);
            feedback.setText("Signing you in securely...");
            feedback.setForeground(Theme.MUTED);
            new SwingWorker<Session, Void>() {
                @Override protected Session doInBackground() {
                    try { return auth.signIn(universityId, entered); }
                    finally { Arrays.fill(entered, '\0'); }
                }
                @Override protected void done() {
                    submit.setEnabled(true);
                    try {
                        Session session = get();
                        password.clear();
                        if (attemptEpoch != navigationEpoch || !SignInPanel.this.isShowing()) {
                            if (auth.isActive(session)) auth.signOut();
                            setFeedback("", false);
                            return;
                        }
                        setFeedback("", false);
                        showDashboard(session);
                    } catch (Exception ex) {
                        error(feedback, ex);
                        password.clear();
                    }
                }
            }.execute();
        }
    }

    private JPanel buildRoles() {
        JPanel c = column(580);
        c.setPreferredSize(new Dimension(580, 560));

        UiKit.Button back = new UiKit.Button("←  Back", UiKit.Button.Style.SUBTLE);
        back.addActionListener(e -> showWelcome());
        c.add(back);
        c.add(UiKit.space(16));
        c.add(kicker("STEP 01 OF 02  /  ACCOUNT ROLE"));
        c.add(UiKit.space(8));
        c.add(UiKit.serif("Choose your role", 32, true, Theme.INK));
        c.add(UiKit.space(6));
        c.add(UiKit.text("Select the capacity in which you will use the platform.", 14, false, Theme.MUTED));
        c.add(UiKit.space(22));
        c.add(UiKit.separator());

        c.add(roleLedgerRow("01", "Student / User", "Solve challenges, track submissions, and build local progress.", Role.USER, "Continue as User"));
        c.add(UiKit.separator());
        c.add(roleLedgerRow("02", "Coach", "Author problems, curate hidden test cases, and review student code. Passcode required.", Role.COACH, "Continue as Coach"));
        c.add(UiKit.separator());
        c.add(roleLedgerRow("03", "Administrator", "Manage the local account directory and all challenges. Passcode required.", Role.ADMINISTRATOR, "Continue as Admin"));
        c.add(UiKit.separator());

        c.add(UiKit.space(18));
        JLabel note = UiKit.html("Role boundaries are enforced inside the authentication service, not merely in the interface.", 12, Theme.SUBTLE);
        note.setPreferredSize(new Dimension(560, 30));
        c.add(note);
        return page(c);
    }

    private JPanel roleLedgerRow(String number, String title, String description, Role role, String buttonText) {
        JPanel row = new JPanel(new BorderLayout(18, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(18, 2, 18, 2));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel num = UiKit.mono(number, 18, true, Theme.ACCENT);
        num.setVerticalAlignment(SwingConstants.TOP);
        num.setPreferredSize(new Dimension(34, 40));
        row.add(num, BorderLayout.WEST);

        JPanel copy = UiKit.vertical(4);
        copy.add(UiKit.serif(title, 19, true, Theme.INK));
        copy.add(UiKit.space(4));
        JLabel desc = UiKit.html(safe(description), 13, Theme.MUTED);
        desc.setPreferredSize(new Dimension(300, 38));
        copy.add(desc);
        row.add(copy, BorderLayout.CENTER);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        UiKit.Button choose = new UiKit.Button(buttonText + "  →", UiKit.Button.Style.SECONDARY);
        choose.setPreferredSize(new Dimension(184, 42));
        choose.addActionListener(e -> showRegistration(role));
        right.add(choose);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private final class RegistrationPanel extends JPanel {
        private final Role role;
        private final UiKit.Field universityId = new UiKit.Field("UNIVERSITY ID", "Your official University ID", false);
        private final UiKit.Field fullName = new UiKit.Field("FULL NAME", "First and last name", false);
        private final UiKit.Field password = new UiKit.Field("PASSWORD", "8+ characters, letter and number", true);
        private final UiKit.Field confirm = new UiKit.Field("CONFIRM PASSWORD", "Repeat the password", true);
        private final UiKit.Field passcode;
        private final JLabel feedback = errorLabel();
        private final UiKit.Avatar avatar = new UiKit.Avatar(72, null, "AQU");
        private final JLabel photoText = UiKit.text("No photo selected (optional)", 13, false, Theme.MUTED);
        private final UiKit.Button create = new UiKit.Button("Create my account     →", UiKit.Button.Style.PRIMARY);
        private byte[] picture;

        RegistrationPanel(Role role) {
            this.role = role;
            passcode = role == Role.USER ? null : new UiKit.Field(
                    "ROLE PASSCODE", "Enter your role's passcode", true);
            setOpaque(false);
            setLayout(new BorderLayout());
            JPanel c = column(580);
            c.setPreferredSize(new Dimension(580, role == Role.USER ? 590 : 690));

            UiKit.Button back = new UiKit.Button("←  Change role", UiKit.Button.Style.SUBTLE);
            back.addActionListener(e -> showRoles());
            c.add(back);
            c.add(UiKit.space(12));
            c.add(kicker("STEP 02 OF 02  /  CREATE ACCOUNT"));
            c.add(UiKit.space(6));

            JPanel headRow = UiKit.flexibleRow(
                    UiKit.serif("Create your account", 30, true, Theme.INK),
                    UiKit.rolePill(role.displayName(), role == Role.USER ? Theme.CYAN : Theme.ACCENT));
            headRow.setMaximumSize(new Dimension(580, 40));
            c.add(headRow);
            c.add(UiKit.space(18));

            JPanel identityRow = new JPanel(new GridLayout(1, 2, 14, 0));
            identityRow.setOpaque(false);
            identityRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            identityRow.add(universityId);
            identityRow.add(fullName);
            identityRow.setMaximumSize(new Dimension(580, 72));
            c.add(identityRow);
            c.add(UiKit.space(10));

            JPanel secretRow = new JPanel(new GridLayout(1, 2, 14, 0));
            secretRow.setOpaque(false);
            secretRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            secretRow.add(password);
            secretRow.add(confirm);
            secretRow.setMaximumSize(new Dimension(580, 72));
            c.add(secretRow);
            c.add(UiKit.space(10));

            if (passcode != null) {
                fillWidth(passcode);
                c.add(passcode);
                c.add(UiKit.space(6));
                JLabel note = UiKit.html("This role requires an authorized passcode. Your code is never displayed.", 12, Theme.SUBTLE);
                note.setPreferredSize(new Dimension(560, 26));
                fillWidth(note);
                c.add(note);
            }
            c.add(UiKit.space(14));
            c.add(UiKit.separator());
            c.add(UiKit.space(14));

            JPanel photoRow = new JPanel(new BorderLayout(16, 0));
            photoRow.setOpaque(false);
            photoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            photoRow.setMaximumSize(new Dimension(580, 76));
            photoRow.add(avatar, BorderLayout.WEST);

            JPanel photoControls = UiKit.vertical(3);
            photoControls.add(UiKit.text("Profile picture", 14, true, Theme.INK));
            photoControls.add(UiKit.space(2));
            photoControls.add(photoText);
            photoRow.add(photoControls, BorderLayout.CENTER);

            JPanel btnWrap = new JPanel(new GridBagLayout());
            btnWrap.setOpaque(false);
            UiKit.Button pictureButton = new UiKit.Button("Upload / Camera / Preview", UiKit.Button.Style.SECONDARY);
            pictureButton.setFont(Theme.font(12, Font.BOLD));
            pictureButton.setBorder(new EmptyBorder(9, 14, 9, 14));
            btnWrap.add(pictureButton);
            photoRow.add(btnWrap, BorderLayout.EAST);
            c.add(photoRow);

            pictureButton.addActionListener(e -> {
                PhotoDialog.Result result = PhotoDialog.choose(AuthFrame.this, picture, fullName.getText());
                if (result.confirmed()) {
                    picture = result.picture() == null ? null : result.picture().clone();
                    avatar.setData(picture, fullName.getText());
                    photoText.setText(picture == null ? "No photo selected (optional)" : "Photo ready to save");
                }
            });

            c.add(UiKit.space(12));
            feedback.setPreferredSize(new Dimension(580, 44));
            c.add(feedback);
            c.add(UiKit.space(6));

            create.setPreferredSize(new Dimension(580, 48));
            fillWidth(create);
            c.add(create);
            create.addActionListener(e -> register());
            if (passcode != null) passcode.onEnter(this::register);
            else confirm.onEnter(this::register);
            add(UiKit.scroll(UiKit.centered(c, 22)), BorderLayout.CENTER);
        }

        private void register() {
            if (!create.isEnabled()) return;
            String id = universityId.getText(), name = fullName.getText();
            byte[] photo = picture == null ? null : picture.clone();
            char[] secret = password.getPassword(), again = confirm.getPassword(), code = passcode == null ? new char[0] : passcode.getPassword();
            create.setEnabled(false);
            feedback.setForeground(Theme.MUTED);
            feedback.setText("Creating your account...");
            new SwingWorker<UserAccount, Void>() {
                @Override protected UserAccount doInBackground() {
                    try { return auth.register(role, id, name, secret, again, code, photo); }
                    finally { Arrays.fill(secret, '\0'); Arrays.fill(again, '\0'); Arrays.fill(code, '\0'); }
                }
                @Override protected void done() {
                    create.setEnabled(true);
                    try {
                        UserAccount added = get();
                        password.clear();
                        confirm.clear();
                        if (passcode != null) passcode.clear();
                        picture = null;
                        showSignIn(added.universityId(), "Account created successfully. Sign in to continue.");
                    } catch (Exception ex) { error(feedback, ex); }
                }
            }.execute();
        }
    }

    private final class DashboardPanel extends JPanel {
        private final JPanel body = new JPanel(new BorderLayout());
        private final UserAccount owner;
        private final Session session;
        private final LearningViews workspace;
        private final Map<String, UiKit.NavTab> tabsByKey = new LinkedHashMap<>();
        private final UiKit.Avatar miniAvatar;

        DashboardPanel() {
            owner = auth.requireUser();
            session = auth.activeSession();
            setOpaque(false);
            setLayout(new BorderLayout());

            workspace = new LearningViews(AuthFrame.this, auth, learning, session,
                    this::setLearningBody, () -> showSignIn("", "Your session has ended. Sign in again."), drafts,
                    this::markActiveTab, this::openCpPath);

            // Unified single-row editorial masthead
            JPanel masthead = new JPanel(new BorderLayout(16, 0)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D a = (Graphics2D) g.create();
                    a.setColor(Theme.BG_ALT);
                    a.fillRect(0, 0, getWidth(), getHeight());
                    a.setColor(Theme.ACCENT);
                    a.fillRect(0, 0, getWidth(), 2);
                    a.setColor(Theme.BORDER);
                    a.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                    a.dispose();
                }
            };
            masthead.setOpaque(false);
            masthead.setBorder(new EmptyBorder(8, 22, 6, 22));

            // Left: monogram mark + brand title
            JPanel leftBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            leftBrand.setOpaque(false);
            JComponent seal = new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(26, 26); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D a = (Graphics2D) g.create();
                    a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    a.setColor(Theme.DARK_SURFACE);
                    a.fillRect(0, 0, getWidth(), getHeight());
                    a.setColor(Theme.ACCENT);
                    a.fillRect(0, getHeight() - 3, getWidth(), 3);
                    a.setColor(Theme.WHITE);
                    a.setFont(Theme.serif(14, Font.BOLD));
                    FontMetrics fm = a.getFontMetrics();
                    a.drawString("A", (getWidth() - fm.stringWidth("A")) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent() - 1);
                    a.dispose();
                }
            };
            leftBrand.add(seal);
            leftBrand.add(UiKit.serif("AQU Coding", 16, true, Theme.INK));
            masthead.add(leftBrand, BorderLayout.WEST);

            // Center: flat typographic nav tabs with bottom indicator
            JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            nav.setOpaque(false);
            addTab(nav, "home", "Home", workspace::openHome);
            addTab(nav, "problems", "Problems", workspace::openCatalog);
            addTab(nav, "cp-path", "CP Path", this::openCpPath);
            addTab(nav, "history", "History", workspace::openMySubmissions);
            addTab(nav, "ranks", "Ranks", workspace::openLeaderboard);
            addTab(nav, "profile", "Profile", this::openProfile);
            addTab(nav, "security", "Security", this::openSecurity);
            if (owner.role() == Role.COACH || owner.role() == Role.ADMINISTRATOR)
                addTab(nav, "studio", "Studio", workspace::openStudio);
            if (owner.role() == Role.ADMINISTRATOR)
                addTab(nav, "admin", "Admin", this::openDirectory);
            masthead.add(nav, BorderLayout.CENTER);

            // Right: user identity + Sign Out
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
            right.setOpaque(false);
            miniAvatar = new UiKit.Avatar(28, owner.profileImage(), owner.fullName());
            right.add(miniAvatar);
            JPanel who = UiKit.vertical(0);
            who.add(UiKit.text(owner.fullName(), 12, true, Theme.INK));
            who.add(UiKit.mono(owner.role().displayName().toUpperCase(Locale.ROOT), 9, true, Theme.MUTED));
            right.add(who);
            UiKit.Button out = new UiKit.Button("Sign Out", UiKit.Button.Style.DANGER);
            out.setFont(Theme.font(12, Font.BOLD));
            out.setBorder(new EmptyBorder(7, 14, 7, 14));
            out.addActionListener(e -> signOut());
            right.add(out);
            masthead.add(right, BorderLayout.EAST);

            add(masthead, BorderLayout.NORTH);
            body.setOpaque(false);
            add(body, BorderLayout.CENTER);
            workspace.openHome();
        }

        private void addTab(JPanel nav, String key, String text, Runnable action) {
            UiKit.NavTab tab = new UiKit.NavTab(text);
            tab.addActionListener(e -> {
                markActiveTab(key);
                action.run();
            });
            tabsByKey.put(key, tab);
            nav.add(tab);
        }

        private void markActiveTab(String key) {
            for (var entry : tabsByKey.entrySet()) {
                entry.getValue().setActive(entry.getKey().equals(key));
            }
        }

        private boolean verify() {
            try {
                if (!auth.isActive(session)) throw new AuthException("Session ended.");
                auth.requireUser();
                return true;
            } catch (AuthException ex) {
                showSignIn("", "Session ended. Sign in to continue.");
                return false;
            }
        }

        private void setBody(Component view) {
            if (!verify()) return;
            JPanel holder = new JPanel(new BorderLayout());
            holder.setOpaque(false);
            holder.add(UiKit.scroll(UiKit.centered(view, 22)), BorderLayout.CENTER);
            body.removeAll();
            body.add(holder, BorderLayout.CENTER);
            body.revalidate();
            body.repaint();
        }

        private void setLearningBody(JComponent view) {
            if (!verify()) return;
            body.removeAll();
            body.add(view, BorderLayout.CENTER);
            body.revalidate();
            body.repaint();
        }

        private void openCpPath() {
            if (!verify()) return;
            markActiveTab("cp-path");
            setLearningBody(new CpRoadmapView(AuthFrame.this, cpService, learning, workspace::openProblem));
        }

        private void openProfile() {
            if (!verify()) return;
            markActiveTab("profile");
            UserAccount current = auth.requireUser();
            miniAvatar.setData(current.profileImage(), current.fullName());

            JPanel dossier = new JPanel(new BorderLayout(42, 0));
            dossier.setOpaque(false);
            dossier.setPreferredSize(new Dimension(760, 390));

            // Left identity plate
            JPanel left = UiKit.vertical(10);
            left.setPreferredSize(new Dimension(210, 360));
            UiKit.Avatar bigAvatar = new UiKit.Avatar(116, current.profileImage(), current.fullName());
            left.add(bigAvatar);
            left.add(UiKit.space(16));
            left.add(UiKit.rolePill(current.role().displayName(), current.role() == Role.USER ? Theme.CYAN : Theme.ACCENT));
            left.add(UiKit.space(16));
            UiKit.Button edit = new UiKit.Button("Change profile picture", UiKit.Button.Style.SECONDARY);
            edit.setFont(Theme.font(12, Font.BOLD));
            edit.addActionListener(e -> editPicture());
            left.add(edit);
            dossier.add(left, BorderLayout.WEST);

            // Right ruled ledger
            JPanel right = UiKit.vertical(6);
            right.add(kicker("PROFILE  /  IDENTITY DOSSIER"));
            right.add(UiKit.space(6));
            right.add(UiKit.serif(current.fullName(), 30, true, Theme.INK));
            right.add(UiKit.space(18));
            right.add(UiKit.separator());
            right.add(dossierRow("UNIVERSITY ID", current.universityId()));
            right.add(UiKit.separator());
            right.add(dossierRow("ACCOUNT ROLE", current.role().displayName()));
            right.add(UiKit.separator());
            right.add(dossierRow("MEMBER SINCE", DATE.format(current.createdAt())));
            right.add(UiKit.separator());
            right.add(dossierRow("STORAGE MODE", "Local profile on this computer"));
            right.add(UiKit.separator());
            dossier.add(right, BorderLayout.CENTER);

            setBody(dossier);
        }

        private JPanel dossierRow(String label, String value) {
            JPanel row = new JPanel(new BorderLayout(20, 0));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(13, 0, 13, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel k = UiKit.mono(label, 11, true, Theme.SUBTLE);
            k.setPreferredSize(new Dimension(140, 20));
            row.add(k, BorderLayout.WEST);
            row.add(UiKit.text(value, 15, true, Theme.INK), BorderLayout.CENTER);
            return row;
        }

        private void editPicture() {
            if (!verify()) return;
            UserAccount a = auth.requireUser();
            PhotoDialog.Result result = PhotoDialog.choose(AuthFrame.this, a.profileImage(), a.fullName());
            if (!result.confirmed()) return;
            byte[] selected = result.picture();
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() { auth.changeProfilePicture(selected); return null; }
                @Override protected void done() {
                    try { get(); if (auth.isActive(session)) openProfile(); }
                    catch (Exception ex) { showMessage("Photo update failed", ex.getMessage()); }
                }
            }.execute();
        }

        private void openSecurity() {
            if (!verify()) return;
            markActiveTab("security");

            JPanel split = new JPanel(new BorderLayout(44, 0));
            split.setOpaque(false);
            split.setPreferredSize(new Dimension(780, 400));

            JPanel notes = UiKit.vertical(8);
            notes.setPreferredSize(new Dimension(250, 360));
            notes.add(kicker("ACCOUNT SECURITY"));
            notes.add(UiKit.space(8));
            notes.add(UiKit.serif("Change password", 28, true, Theme.INK));
            notes.add(UiKit.space(12));
            notes.add(UiKit.html("Verify your current password before saving a new one. Passwords are stored with per-account PBKDF2-HMAC-SHA256 hashes.", 13, Theme.MUTED));
            notes.add(UiKit.space(22));
            notes.add(UiKit.separator());
            notes.add(UiKit.space(14));
            notes.add(UiKit.mono("REQUIREMENTS", 10, true, Theme.SUBTLE));
            notes.add(UiKit.space(6));
            notes.add(UiKit.text("• At least 8 characters", 12, false, Theme.MUTED));
            notes.add(UiKit.space(3));
            notes.add(UiKit.text("• Includes letter & digit", 12, false, Theme.MUTED));
            split.add(notes, BorderLayout.WEST);

            JPanel form = UiKit.vertical(10);
            UiKit.Field old = new UiKit.Field("CURRENT PASSWORD", "Your existing password", true);
            UiKit.Field next = new UiKit.Field("NEW PASSWORD", "8+ characters, letter and number", true);
            UiKit.Field confirm = new UiKit.Field("CONFIRM NEW PASSWORD", "Repeat your new password", true);
            fillWidth(old); fillWidth(next); fillWidth(confirm);
            form.add(old); form.add(UiKit.space(12));
            form.add(next); form.add(UiKit.space(12));
            form.add(confirm); form.add(UiKit.space(10));
            JLabel feedback = errorLabel();
            feedback.setPreferredSize(new Dimension(440, 40));
            form.add(feedback);
            form.add(UiKit.space(6));
            UiKit.Button update = new UiKit.Button("Update password", UiKit.Button.Style.PRIMARY);
            update.setPreferredSize(new Dimension(220, 44));
            update.addActionListener(e -> {
                if (!verify() || !update.isEnabled()) return;
                char[] a = old.getPassword(), b = next.getPassword(), c = confirm.getPassword();
                update.setEnabled(false);
                feedback.setText("Updating your password...");
                feedback.setForeground(Theme.MUTED);
                new SwingWorker<Void, Void>() {
                    @Override protected Void doInBackground() {
                        try { auth.changePassword(a, b, c); return null; }
                        finally { Arrays.fill(a, '\0'); Arrays.fill(b, '\0'); Arrays.fill(c, '\0'); }
                    }
                    @Override protected void done() {
                        update.setEnabled(true);
                        old.clear(); next.clear(); confirm.clear();
                        try { get(); if (auth.isActive(session)) info(feedback, "Password updated successfully."); }
                        catch (Exception ex) { error(feedback, ex); }
                    }
                }.execute();
            });
            form.add(update);
            split.add(form, BorderLayout.CENTER);

            setBody(split);
        }

        private void openDirectory() {
            try { auth.requireRole(Role.ADMINISTRATOR); }
            catch (AuthException ex) { showMessage("Access denied", ex.getMessage()); return; }
            markActiveTab("admin");
            List<AccountSummary> list = auth.administrationDirectory();

            JPanel wrap = new JPanel(new BorderLayout(0, 16));
            wrap.setOpaque(false);
            wrap.setBorder(new EmptyBorder(22, 28, 22, 28));

            JPanel header = new JPanel(new BorderLayout(12, 0));
            header.setOpaque(false);
            JPanel titles = UiKit.vertical(4);
            titles.add(kicker("ADMINISTRATOR  /  LOCAL DIRECTORY"));
            titles.add(UiKit.space(4));
            titles.add(UiKit.serif("Registered accounts", 28, true, Theme.INK));
            header.add(titles, BorderLayout.WEST);
            JLabel countLabel = UiKit.mono(list.size() + " ACCOUNT(S) ON THIS DEVICE", 11, true, Theme.MUTED);
            countLabel.setVerticalAlignment(SwingConstants.BOTTOM);
            header.add(countLabel, BorderLayout.EAST);
            wrap.add(header, BorderLayout.NORTH);

            DefaultTableModel m = new DefaultTableModel(new Object[]{"University ID", "Name", "Role"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            for (AccountSummary s : list) m.addRow(new Object[]{s.universityId(), s.fullName(), s.role().displayName()});
            JTable table = new JTable(m);
            table.setRowHeight(40);
            table.setFont(Theme.font(13, Font.PLAIN));
            table.setForeground(Theme.INK);
            table.setBackground(Theme.PANEL);
            table.setSelectionBackground(new Color(184, 82, 36, 32));
            table.setSelectionForeground(Theme.INK);
            table.setGridColor(Theme.BORDER);
            table.setShowHorizontalLines(true);
            table.setShowVerticalLines(false);
            table.setIntercellSpacing(new Dimension(0, 1));
            table.getTableHeader().setBackground(Theme.BG_ALT);
            table.getTableHeader().setForeground(Theme.MUTED);
            table.getTableHeader().setFont(Theme.mono(11, Font.BOLD));
            UiKit.styleTableHeader(table);
            table.setFillsViewportHeight(true);
            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                    JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                    l.setBorder(new EmptyBorder(0, 14, 0, 14));
                    if (!sel) l.setBackground(r % 2 == 0 ? Theme.PANEL : Theme.BG);
                    if (c == 0) {
                        l.setFont(Theme.mono(13, Font.BOLD));
                        l.setForeground(Theme.CYAN);
                    } else if (c == 2) {
                        l.setFont(Theme.mono(11, Font.BOLD));
                        String v = String.valueOf(val);
                        l.setForeground(v.contains("Admin") ? Theme.ACCENT : v.contains("Coach") ? Theme.AMBER : Theme.MUTED);
                    } else {
                        l.setFont(Theme.font(14, Font.BOLD));
                        l.setForeground(Theme.INK);
                    }
                    return l;
                }
            });

            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.BORDER));
            scroll.getViewport().setBackground(Theme.PANEL);
            UiKit.styleScrollBar(scroll.getVerticalScrollBar(), Theme.BG, Theme.BORDER_STRONG);
            wrap.add(scroll, BorderLayout.CENTER);

            JPanel footer = new JPanel(new BorderLayout(12, 0));
            footer.setOpaque(false);
            UiKit.Button assign = new UiKit.Button("Change selected account role", UiKit.Button.Style.SECONDARY);
            assign.addActionListener(e -> {
                int index = table.getSelectedRow();
                if (index < 0) { showMessage("Select account", "Select an account row first."); return; }
                String id = Objects.toString(m.getValueAt(table.convertRowIndexToModel(index), 0));
                Role chosen = (Role) JOptionPane.showInputDialog(AuthFrame.this,
                        "Choose a new role for " + id + ". This action requires Administrator permissions.",
                        "Change account role", JOptionPane.QUESTION_MESSAGE, null, Role.values(), Role.USER);
                if (chosen == null) return;
                int yes = JOptionPane.showConfirmDialog(AuthFrame.this, "Assign " + chosen.displayName() + " to " + id + "?",
                        "Confirm role change", JOptionPane.YES_NO_OPTION);
                if (yes != JOptionPane.YES_OPTION) return;
                try { auth.changeAccountRole(id, chosen); openDirectory(); }
                catch (Exception ex) { showMessage("Role change blocked", ex.getMessage()); }
            });
            footer.add(assign, BorderLayout.WEST);
            footer.add(UiKit.text("Only local account IDs, names, and roles are displayed.", 12, false, Theme.SUBTLE), BorderLayout.EAST);
            wrap.add(footer, BorderLayout.SOUTH);

            setLearningBody(wrap);
        }

        private void showMessage(String title, String message) {
            JOptionPane.showMessageDialog(AuthFrame.this, message == null ? "Operation failed" : message, title, JOptionPane.WARNING_MESSAGE);
        }
    }
}
