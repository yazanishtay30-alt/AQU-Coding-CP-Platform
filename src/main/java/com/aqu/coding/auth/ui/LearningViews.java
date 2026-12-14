package com.aqu.coding.auth.ui;

import com.aqu.coding.auth.learning.*;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.service.*;
import java.awt.*;
import java.awt.event.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import javax.swing.undo.UndoManager;

/** All interactive learning screens; business rules remain in LearningService. */
public final class LearningViews {
    private final JFrame frame;
    private final AuthService auth;
    private final LearningService service;
    private final Session login;
    private final Consumer<JComponent> navigate;
    private final Runnable onSessionExpired;
    private final DraftStore drafts;
    private final Consumer<String> tabSync;
    private final Runnable openCpPath;
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("MMM d, yyyy  HH:mm").withZone(ZoneId.systemDefault());

    public LearningViews(JFrame frame, AuthService auth, LearningService service, Session login,
                         Consumer<JComponent> navigate, Runnable onSessionExpired, DraftStore drafts) {
        this(frame, auth, service, login, navigate, onSessionExpired, drafts, k -> { }, () -> { });
    }

    public LearningViews(JFrame frame, AuthService auth, LearningService service, Session login,
                         Consumer<JComponent> navigate, Runnable onSessionExpired, DraftStore drafts,
                         Consumer<String> tabSync) {
        this(frame, auth, service, login, navigate, onSessionExpired, drafts, tabSync, () -> { });
    }

    public LearningViews(JFrame frame, AuthService auth, LearningService service, Session login,
                         Consumer<JComponent> navigate, Runnable onSessionExpired, DraftStore drafts,
                         Consumer<String> tabSync, Runnable openCpPath) {
        this.frame = Objects.requireNonNull(frame);
        this.auth = Objects.requireNonNull(auth);
        this.service = Objects.requireNonNull(service);
        this.login = Objects.requireNonNull(login);
        this.navigate = Objects.requireNonNull(navigate);
        this.onSessionExpired = Objects.requireNonNull(onSessionExpired);
        this.drafts = Objects.requireNonNull(drafts);
        this.tabSync = tabSync == null ? k -> { } : tabSync;
        this.openCpPath = openCpPath == null ? () -> { } : openCpPath;
    }

    private boolean allowed() {
        if (!auth.isActive(login)) { onSessionExpired.run(); return false; }
        try { auth.requireUser(); return true; }
        catch (RuntimeException ex) { onSessionExpired.run(); return false; }
    }

    private void show(String tabKey, JComponent panel) {
        if (allowed()) {
            tabSync.accept(tabKey);
            navigate.accept(panel);
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(frame, message, "AQU Coding", JOptionPane.WARNING_MESSAGE);
    }

    private void error(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && (cause instanceof java.util.concurrent.ExecutionException || cause instanceof java.util.concurrent.CompletionException))
            cause = cause.getCause();
        warn(cause.getMessage() == null ? "Unexpected error. Check application logs." : cause.getMessage());
    }

    private static JLabel text(String value, int size, boolean bold, Color color) { return UiKit.text(value, size, bold, color); }

    private static JPanel column(int gap) {
        JPanel p = new JPanel() {
            @Override protected void addImpl(Component child, Object constraints, int index) {
                if (child instanceof JComponent jc) jc.setAlignmentX(Component.LEFT_ALIGNMENT);
                super.addImpl(child, constraints, index);
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static JPanel row(int gap) { return UiKit.horizontal(gap); }

    private static UiKit.Button button(String label, UiKit.Button.Style kind, Runnable action) {
        UiKit.Button b = new UiKit.Button(label, kind);
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JTextArea area(String value, boolean editable, int size) {
        JTextArea a = new JTextArea(value);
        a.setEditable(editable);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(Theme.font(size, Font.PLAIN));
        a.setForeground(Theme.INK);
        a.setBackground(Theme.INPUT);
        a.setCaretColor(Theme.ACCENT);
        a.setSelectionColor(new Color(184, 82, 36, 48));
        a.setBorder(new EmptyBorder(10, 12, 10, 12));
        return a;
    }

    private static JTextField input(String value, String hint) {
        UiKit.HintTextField f = new UiKit.HintTextField(hint);
        f.setText(value);
        f.setFont(Theme.font(14, Font.PLAIN));
        f.setBackground(Theme.INPUT);
        f.setForeground(Theme.INK);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_STRONG),
                new EmptyBorder(8, 12, 8, 12)));
        return f;
    }

    private static JComboBox<String> combo(String[] opts) {
        JComboBox<String> c = new JComboBox<>(opts);
        UiKit.styleCombo(c, false);
        c.setPreferredSize(new Dimension(150, 36));
        return c;
    }

    private static JScrollPane scroll(Component view) {
        JScrollPane s = new JScrollPane(view);
        s.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.BORDER));
        s.getViewport().setBackground(Theme.PANEL);
        UiKit.styleScrollBar(s.getVerticalScrollBar(), Theme.BG, Theme.BORDER_STRONG);
        return s;
    }

    private static JScrollPane darkScroll(Component view) {
        JScrollPane s = new JScrollPane(view);
        s.setBorder(BorderFactory.createLineBorder(Theme.DARK_BORDER));
        s.getViewport().setBackground(Theme.DARK_SURFACE);
        UiKit.styleScrollBar(s.getVerticalScrollBar(), Theme.DARK_SURFACE, Theme.DARK_BORDER);
        return s;
    }

    private static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(Theme.font(13, Font.PLAIN));
        t.setRowHeight(40);
        t.setForeground(Theme.INK);
        t.setBackground(Theme.PANEL);
        t.setSelectionBackground(new Color(184, 82, 36, 30));
        t.setSelectionForeground(Theme.INK);
        t.setGridColor(Theme.BORDER);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.getTableHeader().setBackground(Theme.BG_ALT);
        t.getTableHeader().setForeground(Theme.MUTED);
        t.getTableHeader().setFont(Theme.mono(11, Font.BOLD));
        UiKit.styleTableHeader(t);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static JPanel page(String eyebrow, String title, String subtitle, JComponent center, Component headerRight) {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel top = new JPanel(new BorderLayout(16, 0));
        top.setOpaque(false);
        JPanel headings = column(4);
        headings.add(UiKit.mono(eyebrow, 11, true, Theme.ACCENT));
        headings.add(UiKit.space(4));
        headings.add(UiKit.serif(title, 28, true, Theme.INK));
        if (subtitle != null && !subtitle.isBlank()) {
            headings.add(UiKit.space(4));
            headings.add(text(subtitle, 13, false, Theme.MUTED));
        }
        top.add(headings, BorderLayout.WEST);
        if (headerRight != null) {
            JPanel rightWrap = new JPanel(new GridBagLayout());
            rightWrap.setOpaque(false);
            rightWrap.add(headerRight);
            top.add(rightWrap, BorderLayout.EAST);
        }
        root.add(top, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private static String truncate(String s, int size) { return s.length() <= size ? s : s.substring(0, size - 1) + "…"; }

    private static void onChange(JTextComponent control, Runnable listener) {
        control.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { listener.run(); }
            @Override public void removeUpdate(DocumentEvent e) { listener.run(); }
            @Override public void changedUpdate(DocumentEvent e) { listener.run(); }
        });
    }

    private static Color difficultyColor(Difficulty d) {
        return switch (d) {
            case EASY -> Theme.SUCCESS;
            case MEDIUM -> Theme.AMBER;
            case HARD -> Theme.ACCENT;
        };
    }

    private static Color difficultyColor(String name) {
        if ("EASY".equalsIgnoreCase(name)) return Theme.SUCCESS;
        if ("MEDIUM".equalsIgnoreCase(name)) return Theme.AMBER;
        if ("HARD".equalsIgnoreCase(name)) return Theme.ACCENT;
        return Theme.MUTED;
    }

    // =========================================================================
    // HOME DASHBOARD: Editorial Broadsheet (Asymmetric Split + Topic Matrix)
    // =========================================================================
    public void openHome() {
        if (!allowed()) return;
        UserAccount user = auth.requireUser();
        ProgressSummary current = service.myProgress();
        List<CodingProblem> catalog = service.catalog();
        Set<String> solvedIds = service.solvedProblemIds();
        int available = catalog.size();

        // Compute difficulty counts & topic breakdown directly from live catalog
        int easyTotal = 0, easyDone = 0, medTotal = 0, medDone = 0, hardTotal = 0, hardDone = 0;
        Map<String, int[]> topicCounts = new LinkedHashMap<>();
        CodingProblem nextProblem = null;
        for (CodingProblem p : catalog) {
            boolean done = solvedIds.contains(p.id());
            if (!done && nextProblem == null) nextProblem = p;
            switch (p.difficulty()) {
                case EASY -> { easyTotal++; if (done) easyDone++; }
                case MEDIUM -> { medTotal++; if (done) medDone++; }
                case HARD -> { hardTotal++; if (done) hardDone++; }
            }
            int[] counts = topicCounts.computeIfAbsent(p.topic(), k -> new int[2]);
            counts[1]++;
            if (done) counts[0]++;
        }
        if (nextProblem == null && !catalog.isEmpty()) nextProblem = catalog.get(0);

        JPanel sheet = new JPanel(new BorderLayout(0, 26));
        sheet.setOpaque(false);
        sheet.setBorder(new EmptyBorder(24, 30, 28, 30));

        // --- TOP BAND: Asymmetric Greeting (Left) + Segmented Progress Ledger (Right) ---
        JPanel topBand = new JPanel(new GridBagLayout());
        topBand.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0; gc.fill = GridBagConstraints.BOTH; gc.weighty = 1.0;

        JPanel lead = column(8);
        lead.setBorder(new EmptyBorder(0, 0, 18, 28));
        lead.add(UiKit.mono("AQU CODING  /  LEARNING BENCH", 11, true, Theme.ACCENT));
        lead.add(UiKit.space(6));
        String firstName = user.fullName().trim().split("\\s+")[0];
        lead.add(UiKit.serif("Ready to solve, " + firstName + ".", 32, true, Theme.INK));
        lead.add(UiKit.space(8));
        JTextArea introCopy = area(
                "Practice Java 21, C++17, and Python 3 problems against real public and hidden test cases. Drafts autosave per language on this machine.",
                false, 14);
        introCopy.setOpaque(false);
        introCopy.setBorder(null);
        introCopy.setForeground(Theme.MUTED);
        introCopy.setMaximumSize(new Dimension(540, 56));
        lead.add(introCopy);
        lead.add(UiKit.space(14));
        JPanel ctas = row(10);
        ctas.add(button("Browse " + available + " challenges  →", UiKit.Button.Style.PRIMARY, this::openCatalog));
        ctas.add(button("CP Learning Path", UiKit.Button.Style.SECONDARY, openCpPath));
        ctas.add(button("My submissions", UiKit.Button.Style.SUBTLE, this::openMySubmissions));
        lead.add(ctas);

        gc.gridx = 0; gc.weightx = 0.58;
        topBand.add(lead, gc);

        // Right progress ledger with custom-painted proportional bar
        JPanel ledger = column(10);
        ledger.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
                new EmptyBorder(4, 28, 18, 0)));
        ledger.add(UiKit.mono("YOUR PROGRESS LEDGER", 11, true, Theme.SUBTLE));
        ledger.add(UiKit.space(10));

        JPanel figures = new JPanel(new GridLayout(1, 3, 14, 0));
        figures.setOpaque(false);
        figures.setAlignmentX(Component.LEFT_ALIGNMENT);
        figures.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        figures.add(ledgerStat("SOLVED", current.solved() + " / " + available, Theme.INK));
        figures.add(ledgerStat("TOTAL XP", String.valueOf(current.xp()), Theme.ACCENT));
        figures.add(ledgerStat("ATTEMPTS", String.valueOf(current.submissions()), Theme.CYAN));
        ledger.add(figures);
        ledger.add(UiKit.space(16));

        ledger.add(new MasteryStrip(easyDone, easyTotal, medDone, medTotal, hardDone, hardTotal));
        ledger.add(UiKit.space(8));
        ledger.add(UiKit.mono("EASY 10 XP  ·  MEDIUM 30 XP  ·  HARD 70 XP", 10, false, Theme.SUBTLE));

        gc.gridx = 1; gc.weightx = 0.42;
        topBand.add(ledger, gc);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(topBand, BorderLayout.CENTER);
        topWrap.add(UiKit.separator(), BorderLayout.SOUTH);
        sheet.add(topWrap, BorderLayout.NORTH);

        // --- LOWER BAND: Curriculum Topic Index (Left) + Up Next & Standings (Right) ---
        JPanel lower = new JPanel(new GridBagLayout());
        lower.setOpaque(false);
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridy = 0; lc.fill = GridBagConstraints.BOTH; lc.weighty = 1.0;

        // Left: Interactive 12-Topic Matrix
        JPanel topicsPanel = new JPanel(new BorderLayout(0, 12));
        topicsPanel.setOpaque(false);
        topicsPanel.setBorder(new EmptyBorder(0, 0, 0, 28));
        JPanel topicHeader = UiKit.flexibleRow(
                UiKit.mono("CURRICULUM BY TOPIC", 11, true, Theme.INK),
                UiKit.text("Click a topic to filter problems", 12, false, Theme.SUBTLE));
        topicsPanel.add(topicHeader, BorderLayout.NORTH);

        JPanel topicGrid = new JPanel(new GridLayout(0, 3, 16, 0));
        topicGrid.setOpaque(false);
        for (var entry : topicCounts.entrySet()) {
            String topicName = entry.getKey();
            int done = entry.getValue()[0], total = entry.getValue()[1];
            topicGrid.add(topicIndexRow(topicName, done, total));
        }
        JPanel topicWrap = new JPanel(new BorderLayout());
        topicWrap.setOpaque(false);
        topicWrap.add(topicGrid, BorderLayout.NORTH);
        topicsPanel.add(topicWrap, BorderLayout.CENTER);

        lc.gridx = 0; lc.weightx = 0.60;
        lower.add(topicsPanel, lc);

        // Right: Up Next Spotlight + Local Standings
        JPanel rightCol = column(16);
        rightCol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
                new EmptyBorder(0, 28, 0, 0)));

        if (nextProblem != null) {
            final CodingProblem featured = nextProblem;
            JPanel nextBox = new UiKit.Surface(3, Theme.PANEL, Theme.BORDER, difficultyColor(featured.difficulty()));
            nextBox.setLayout(new BorderLayout(0, 8));
            nextBox.setBorder(new EmptyBorder(16, 18, 16, 18));
            nextBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            nextBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));

            JPanel meta = UiKit.flexibleRow(
                    UiKit.mono("UP NEXT  ·  " + featured.id(), 11, true, Theme.ACCENT),
                    UiKit.mono(featured.difficulty().name() + " · " + featured.difficulty().points() + " XP", 11, true, difficultyColor(featured.difficulty())));
            nextBox.add(meta, BorderLayout.NORTH);

            JPanel mid = column(4);
            mid.add(UiKit.serif(featured.title(), 20, true, Theme.INK));
            mid.add(UiKit.space(3));
            mid.add(text(featured.topic() + "  ·  " + truncate(featured.statement().replace('\n', ' '), 74), 12, false, Theme.MUTED));
            nextBox.add(mid, BorderLayout.CENTER);

            JPanel act = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            act.setOpaque(false);
            UiKit.Button solveBtn = button("Open " + featured.id() + "  →", UiKit.Button.Style.SECONDARY, () -> openProblem(featured.id()));
            solveBtn.setFont(Theme.font(12, Font.BOLD));
            solveBtn.setBorder(new EmptyBorder(7, 14, 7, 14));
            act.add(solveBtn);
            nextBox.add(act, BorderLayout.SOUTH);

            rightCol.add(nextBox);
            rightCol.add(UiKit.space(22));
        }

        // Mini Standings
        JPanel rankHeader = UiKit.flexibleRow(
                UiKit.mono("LOCAL STANDINGS", 11, true, Theme.INK),
                button("View rankings  →", UiKit.Button.Style.SUBTLE, this::openLeaderboard));
        rankHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        rightCol.add(rankHeader);
        rightCol.add(UiKit.space(8));
        rightCol.add(UiKit.separator());

        List<ProgressSummary> topScores = service.leaderboard();
        if (topScores.isEmpty()) {
            rightCol.add(UiKit.space(12));
            rightCol.add(text("No accepted submissions recorded on this device yet.", 13, false, Theme.MUTED));
        } else {
            int limit = Math.min(4, topScores.size());
            for (int i = 0; i < limit; i++) {
                ProgressSummary ps = topScores.get(i);
                JPanel r = new JPanel(new BorderLayout(10, 0));
                r.setOpaque(false);
                r.setBorder(new EmptyBorder(9, 0, 9, 0));
                r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
                r.setAlignmentX(Component.LEFT_ALIGNMENT);
                r.add(UiKit.mono(String.format("%02d", i + 1), 12, true, i == 0 ? Theme.ACCENT : Theme.SUBTLE), BorderLayout.WEST);
                r.add(UiKit.text(ps.studentName(), 13, true, Theme.INK), BorderLayout.CENTER);
                r.add(UiKit.mono(ps.solved() + " solved · " + ps.xp() + " XP", 12, true, Theme.CYAN), BorderLayout.EAST);
                rightCol.add(r);
                rightCol.add(UiKit.separator());
            }
        }

        lc.gridx = 1; lc.weightx = 0.40;
        lower.add(rightCol, lc);
        sheet.add(lower, BorderLayout.CENTER);

        show("home", UiKit.scroll(sheet));
    }

    private JPanel ledgerStat(String label, String value, Color accent) {
        JPanel p = column(2);
        p.add(UiKit.mono(label, 10, true, Theme.SUBTLE));
        p.add(UiKit.space(3));
        p.add(UiKit.serif(value, 26, true, accent));
        return p;
    }

    private JPanel topicIndexRow(String topic, int done, int total) {
        JPanel row = new JPanel(new BorderLayout(8, 0)) {
            private boolean hovered;
            {
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                        new EmptyBorder(10, 6, 10, 6)));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                    @Override public void mouseClicked(MouseEvent e) { openCatalog(topic); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                if (hovered) {
                    g.setColor(Theme.BG_ALT);
                    g.fillRect(0, 0, getWidth(), getHeight() - 1);
                }
                super.paintComponent(g);
            }
        };
        row.add(UiKit.text(topic, 13, true, Theme.INK), BorderLayout.WEST);
        String countText = done + " / " + total;
        row.add(UiKit.mono(countText, 12, done > 0, done == total && total > 0 ? Theme.SUCCESS : Theme.MUTED), BorderLayout.EAST);
        return row;
    }

    /** Custom-painted proportional segmented difficulty bar. */
    private static final class MasteryStrip extends JComponent {
        private final int easyDone, easyTotal, medDone, medTotal, hardDone, hardTotal;

        MasteryStrip(int easyDone, int easyTotal, int medDone, int medTotal, int hardDone, int hardTotal) {
            this.easyDone = easyDone; this.easyTotal = easyTotal;
            this.medDone = medDone; this.medTotal = medTotal;
            this.hardDone = hardDone; this.hardTotal = hardTotal;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(320, 34));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), gap = 6;
            int total = Math.max(1, easyTotal + medTotal + hardTotal);
            int usable = Math.max(60, w - gap * 2);
            int wE = Math.max(20, (int) Math.round(usable * (easyTotal / (double) total)));
            int wM = Math.max(20, (int) Math.round(usable * (medTotal / (double) total)));
            int wH = Math.max(20, usable - wE - wM);

            drawSegment(a, 0, wE, easyDone, easyTotal, Theme.SUCCESS, "EASY");
            drawSegment(a, wE + gap, wM, medDone, medTotal, Theme.AMBER, "MED");
            drawSegment(a, wE + gap + wM + gap, wH, hardDone, hardTotal, Theme.ACCENT, "HARD");
            a.dispose();
        }

        private void drawSegment(Graphics2D a, int x, int w, int done, int total, Color fill, String label) {
            a.setColor(Theme.BG_ALT);
            a.fillRect(x, 0, w, 10);
            if (total > 0 && done > 0) {
                int fw = Math.max(4, (int) Math.round(w * (done / (double) total)));
                a.setColor(fill);
                a.fillRect(x, 0, fw, 10);
            }
            a.setColor(Theme.BORDER);
            a.drawRect(x, 0, w - 1, 9);
            a.setFont(Theme.mono(10, Font.BOLD));
            a.setColor(Theme.MUTED);
            a.drawString(label + " " + done + "/" + total, x, 26);
        }
    }

    // =========================================================================
    // PROBLEM LIBRARY: Full-Bleed Ledger Table with Custom Renderers
    // =========================================================================
    public void openCatalog() {
        openCatalog("All topics");
    }

    public void openCatalog(String initialTopic) {
        if (!allowed()) return;
        List<CodingProblem> all = service.catalog();
        Set<String> done = service.solvedProblemIds();

        JPanel view = new JPanel(new BorderLayout(0, 14));
        view.setOpaque(false);

        JPanel filters = new JPanel(new BorderLayout(12, 0));
        filters.setOpaque(false);
        JTextField search = input("", "Search by ID, title, or topic...");
        search.setToolTipText("Type a title, ID, or topic");

        JComboBox<String> diff = combo(new String[]{"All difficulties", "Easy", "Medium", "Hard"});
        Set<String> tags = new TreeSet<>();
        for (CodingProblem p : all) tags.add(p.topic());
        String[] tagOptions = new String[tags.size() + 1];
        tagOptions[0] = "All topics";
        int k = 1;
        for (String tag : tags) tagOptions[k++] = tag;
        JComboBox<String> topic = combo(tagOptions);
        topic.setPreferredSize(new Dimension(170, 36));
        if (initialTopic != null && tags.contains(initialTopic)) {
            topic.setSelectedItem(initialTopic);
        }

        filters.add(search, BorderLayout.CENTER);
        JPanel right = row(10);
        right.add(diff);
        right.add(topic);
        filters.add(right, BorderLayout.EAST);
        view.add(filters, BorderLayout.NORTH);

        DefaultTableModel m = model("ID", "Challenge", "Topic", "Difficulty", "XP", "Status");
        JTable t = table(m);
        t.getColumnModel().getColumn(0).setPreferredWidth(64);
        t.getColumnModel().getColumn(1).setPreferredWidth(250);
        t.getColumnModel().getColumn(2).setPreferredWidth(140);
        t.getColumnModel().getColumn(3).setPreferredWidth(92);
        t.getColumnModel().getColumn(4).setPreferredWidth(54);
        t.getColumnModel().getColumn(5).setPreferredWidth(110);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) l.setBackground(r % 2 == 0 ? Theme.PANEL : Theme.BG);
                String s = String.valueOf(val);
                switch (c) {
                    case 0 -> { l.setFont(Theme.mono(13, Font.BOLD)); l.setForeground(Theme.CYAN); }
                    case 1 -> { l.setFont(Theme.font(14, Font.BOLD)); l.setForeground(Theme.INK); }
                    case 2 -> { l.setFont(Theme.font(13, Font.PLAIN)); l.setForeground(Theme.MUTED); }
                    case 3 -> { l.setFont(Theme.mono(11, Font.BOLD)); l.setForeground(difficultyColor(s)); }
                    case 4 -> { l.setFont(Theme.mono(13, Font.BOLD)); l.setForeground(Theme.INK); }
                    default -> {
                        boolean solved = s.contains("Solved");
                        l.setFont(Theme.mono(12, solved ? Font.BOLD : Font.PLAIN));
                        l.setForeground(solved ? Theme.SUCCESS : Theme.SUBTLE);
                    }
                }
                return l;
            }
        });

        JLabel countLabel = UiKit.mono(all.size() + " CHALLENGES", 11, true, Theme.MUTED);
        Runnable fill = () -> {
            String query = search.getText().toLowerCase(Locale.ROOT).strip();
            String d = Objects.toString(diff.getSelectedItem(), "");
            String tag = Objects.toString(topic.getSelectedItem(), "");
            m.setRowCount(0);
            for (CodingProblem p : all) {
                if (!query.isEmpty() && !(p.id() + " " + p.title() + " " + p.topic()).toLowerCase(Locale.ROOT).contains(query)) continue;
                if (!d.startsWith("All") && !p.difficulty().name().equalsIgnoreCase(d)) continue;
                if (!tag.equals("All topics") && !p.topic().equals(tag)) continue;
                m.addRow(new Object[]{p.id(), p.title(), p.topic(), p.difficulty().name(), p.difficulty().points(),
                        done.contains(p.id()) ? "✓ Solved" : "Not solved"});
            }
            countLabel.setText(m.getRowCount() + " / " + all.size() + " CHALLENGES");
        };
        fill.run();
        onChange(search, fill);
        diff.addActionListener(e -> fill.run());
        topic.addActionListener(e -> fill.run());

        view.add(scroll(t), BorderLayout.CENTER);

        Runnable open = () -> {
            int selected = t.getSelectedRow();
            if (selected < 0) { warn("Select a problem from the table first."); return; }
            int real = t.convertRowIndexToModel(selected);
            String id = Objects.toString(m.getValueAt(real, 0));
            openProblem(id);
        };
        t.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) open.run(); }
        });

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        JPanel buttons = row(10);
        buttons.add(button("Open selected problem  →", UiKit.Button.Style.PRIMARY, open));
        buttons.add(button("My progress", UiKit.Button.Style.SECONDARY, this::openHome));
        footer.add(buttons, BorderLayout.WEST);
        footer.add(UiKit.mono("DOUBLE-CLICK ANY ROW TO OPEN IN EDITOR", 10, false, Theme.SUBTLE), BorderLayout.EAST);
        view.add(footer, BorderLayout.SOUTH);

        show("problems", page("AQU CODING  /  CHALLENGES", "Problem library",
                "Select a challenge in Java 21, C++17, or Python 3, run public examples, and submit against hidden tests.",
                view, countLabel));
    }

    // =========================================================================
    // CODE EDITOR WORKSPACE: Warm Paper Statement (Left) + Obsidian Bench (Right)
    // =========================================================================
    public void openProblem(String id) {
        if (!allowed()) return;
        CodingProblem problem;
        try { problem = service.findVisible(id); } catch (Exception ex) { error(ex); return; }
        final CodingProblem p = problem;
        String student = auth.requireUser().universityId();

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(10, 18, 14, 18));

        // Compact editorial bar
        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(0, 0, 8, 0)));
        UiKit.Button back = button("←  Problems", UiKit.Button.Style.SUBTLE, this::openCatalog);
        back.setFont(Theme.font(13, Font.BOLD));
        top.add(back, BorderLayout.WEST);

        JPanel name = new JPanel(new BorderLayout(0, 2));
        name.setOpaque(false);
        name.add(UiKit.mono("CHALLENGE  " + p.id() + "  /  " + p.topic().toUpperCase(Locale.ROOT), 10, true, Theme.ACCENT), BorderLayout.NORTH);
        name.add(UiKit.serif(p.title(), 22, true, Theme.INK), BorderLayout.SOUTH);
        top.add(name, BorderLayout.CENTER);
        top.add(UiKit.rolePill(p.difficulty().name() + "  ·  " + p.difficulty().points() + " XP", difficultyColor(p.difficulty())), BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        // Left: Warm Paper Problem Sheet
        JPanel statement = new JPanel(new BorderLayout());
        statement.setBackground(Theme.PANEL);
        statement.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel story = column(10);
        story.add(UiKit.mono("PROBLEM STATEMENT", 11, true, Theme.ACCENT));
        story.add(UiKit.space(8));
        JTextArea description = area(p.statement(), false, 14);
        description.setOpaque(false);
        description.setBorder(null);
        description.setForeground(Theme.INK);
        description.setPreferredSize(new Dimension(260, Math.max(105, p.statement().length() / 34 * 20 + 40)));
        story.add(description);
        story.add(UiKit.space(12));
        story.add(UiKit.separator());
        story.add(UiKit.space(10));
        story.add(UiKit.mono("CONSTRAINTS", 11, true, Theme.CYAN));
        String limits = p.constraints().isBlank() ? "Input constraints not specified by the author." : p.constraints();
        JTextArea constraintText = area(limits, false, 14);
        constraintText.setOpaque(false);
        constraintText.setBorder(null);
        // Reserve sufficient room even when the student narrows the problem pane.
        int lines = limits.lines().mapToInt(line -> Math.max(1, (line.length() + 21) / 22)).sum();
        constraintText.setPreferredSize(new Dimension(200, Math.max(28, lines * 21 + 8)));
        story.add(constraintText);
        story.add(text("Time limit: " + (JudgeRunner.RUN_TIMEOUT_MS / 1000) + " seconds per test", 12, false, Theme.MUTED));
        story.add(UiKit.space(12));
        story.add(UiKit.separator());
        story.add(UiKit.space(12));
        story.add(UiKit.mono("PUBLIC EXAMPLES", 11, true, Theme.CYAN));
        story.add(UiKit.space(6));

        int testNo = 1;
        for (TestCase sample : p.samples()) {
            story.add(UiKit.text("Example " + (testNo++), 12, true, Theme.INK));
            story.add(UiKit.space(4));
            story.add(sampleOutput("INPUT", sample.input()));
            story.add(UiKit.space(4));
            story.add(sampleOutput("EXPECTED OUTPUT", sample.expected()));
            story.add(UiKit.space(10));
        }
        story.add(UiKit.separator());
        story.add(UiKit.space(8));
        story.add(text("Read from stdin and write only the answer to stdout.", 12, false, Theme.MUTED));
        story.add(text("Submit evaluates both public and hidden test cases.", 12, false, Theme.MUTED));
        statement.add(story, BorderLayout.NORTH);

        JScrollPane left = UiKit.scroll(statement);
        left.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        left.getViewport().setBackground(Theme.PANEL);
        left.setMinimumSize(new Dimension(240, 190));

        // Right: Matte Obsidian Compiler Bench
        ProgrammingLanguage[] selected = {ProgrammingLanguage.JAVA};
        String initial;
        try { initial = drafts.load(student, p.id(), selected[0], LanguageTemplates.starter(p, selected[0])); }
        catch (Exception ex) { initial = LanguageTemplates.starter(p, selected[0]); }

        CodeEditor editor = new CodeEditor(initial);

        JPanel editorSide = new JPanel(new BorderLayout(0, 0));
        editorSide.setBackground(Theme.DARK_SURFACE);
        editorSide.setBorder(BorderFactory.createLineBorder(Theme.DARK_BORDER));

        JPanel editorToolbar = new JPanel(new BorderLayout(10, 0));
        editorToolbar.setBackground(Theme.DARK_ALT);
        editorToolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DARK_BORDER),
                new EmptyBorder(8, 14, 8, 12)));
        JLabel fileLabel = UiKit.mono(selected[0].filename().toUpperCase(Locale.ROOT) + "  ·  " + selected[0].displayName(), 12, true, Theme.ACCENT_2);
        editorToolbar.add(fileLabel, BorderLayout.WEST);

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        selector.setOpaque(false);
        selector.add(UiKit.mono("LANGUAGE", 10, true, Theme.DARK_MUTED));
        JComboBox<ProgrammingLanguage> languages = new JComboBox<>(ProgrammingLanguage.values());
        languages.setName("programmingLanguage");
        UiKit.styleCombo(languages, true);
        languages.setPreferredSize(new Dimension(126, 30));
        selector.add(languages);
        editorToolbar.add(selector, BorderLayout.EAST);
        editorSide.add(editorToolbar, BorderLayout.NORTH);

        JTextArea output = new JTextArea("Select a language and run the public examples. Submit to check hidden tests.");
        output.setName("judgeOutput");
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(Theme.mono(12, Font.PLAIN));
        output.setBackground(new Color(16, 18, 22));
        output.setForeground(Theme.DARK_MUTED);
        output.setBorder(new EmptyBorder(10, 14, 10, 14));

        JScrollPane console = darkScroll(output);
        console.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.DARK_BORDER));
        console.setMinimumSize(new Dimension(220, 60));

        JPanel results = new JPanel(new BorderLayout(0, 0));
        results.setBackground(Theme.DARK_ALT);

        JPanel controls = new JPanel(new BorderLayout(8, 0));
        controls.setBackground(Theme.DARK_ALT);
        controls.setBorder(new EmptyBorder(7, 12, 7, 12));
        JPanel leftBtns = row(8);
        UiKit.Button run = new DarkButton("Run Samples", false);
        UiKit.Button submit = button("Submit  →", UiKit.Button.Style.ACCENT, () -> { });
        UiKit.Button save = new DarkButton("Save Draft", true);
        submit.setFont(Theme.font(12, Font.BOLD));
        submit.setBorder(new EmptyBorder(8, 14, 8, 14));
        leftBtns.add(run);
        leftBtns.add(submit);
        leftBtns.add(save);
        controls.add(leftBtns, BorderLayout.WEST);
        controls.add(UiKit.mono("CTRL+Z UNDO  ·  CTRL+Y REDO", 10, false, Theme.DARK_MUTED), BorderLayout.EAST);

        results.add(controls, BorderLayout.NORTH);
        results.add(console, BorderLayout.CENTER);
        results.setMinimumSize(new Dimension(250, 105));

        JSplitPane heightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editor, results);
        heightSplit.setContinuousLayout(true);
        heightSplit.setOneTouchExpandable(false);
        heightSplit.setResizeWeight(.80);
        heightSplit.setDividerSize(7);
        UiKit.styleSplit(heightSplit, true);
        editorSide.add(heightSplit, BorderLayout.CENTER);

        JSplitPane widthSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, editorSide);
        widthSplit.setContinuousLayout(true);
        widthSplit.setOneTouchExpandable(false);
        widthSplit.setResizeWeight(.34);
        widthSplit.setDividerSize(10);
        UiKit.styleSplit(widthSplit, false);
        root.add(widthSplit, BorderLayout.CENTER);

        Runnable saveNow = () -> {
            try { drafts.save(student, p.id(), selected[0], editor.getCode()); }
            catch (Exception ex) { output.setForeground(new Color(240, 106, 118)); output.setText("Could not save draft: " + ex.getMessage()); }
        };
        javax.swing.Timer autosave = new javax.swing.Timer(1250, e -> { if (auth.isActive(login)) saveNow.run(); });
        autosave.setRepeats(false);
        onChange(editor.text(), autosave::restart);
        save.addActionListener(e -> {
            if (!allowed()) return;
            saveNow.run();
            output.setForeground(new Color(98, 204, 146));
            output.setText("Draft saved for " + selected[0].displayName() + ".");
        });
        languages.addActionListener(e -> {
            ProgrammingLanguage next = (ProgrammingLanguage) languages.getSelectedItem();
            if (next == null || next == selected[0] || !allowed()) return;
            if (!run.isEnabled()) {
                languages.setSelectedItem(selected[0]);
                return;
            }
            autosave.stop();
            saveNow.run();
            selected[0] = next;
            String code;
            try { code = drafts.load(student, p.id(), next, LanguageTemplates.starter(p, next)); }
            catch (Exception ex) { code = LanguageTemplates.starter(p, next); output.setText("Could not load this language's draft: " + ex.getMessage()); }
            editor.setCode(code);
            autosave.stop();
            fileLabel.setText(next.filename().toUpperCase(Locale.ROOT) + "  ·  " + next.displayName());
            output.setForeground(Theme.DARK_MUTED);
            output.setText(next.displayName() + " selected. Run Samples to verify your solution.");
        });
        run.addActionListener(e -> evaluate(p, selected[0], editor, output, run, submit, languages, saveNow, false));
        submit.addActionListener(e -> evaluate(p, selected[0], editor, output, run, submit, languages, saveNow, true));

        show("problems", root);
        SwingUtilities.invokeLater(() -> {
            if (widthSplit.isShowing()) widthSplit.setDividerLocation(.34);
            if (heightSplit.isShowing()) heightSplit.setDividerLocation(.79);
        });
    }

    /** Secondary/subtle button tailored for the matte obsidian compiler toolbar. */
    private static final class DarkButton extends UiKit.Button {
        private final boolean textOnly;
        private boolean hov;

        DarkButton(String title, boolean textOnly) {
            super(title, Style.SECONDARY);
            this.textOnly = textOnly;
            setFont(Theme.font(12, Font.BOLD));
            setForeground(textOnly ? Theme.DARK_MUTED : Theme.DARK_TEXT);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hov = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!isEnabled()) a.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            int w = getWidth(), h = getHeight();
            if (!textOnly) {
                a.setColor(hov ? new Color(46, 51, 64) : new Color(36, 40, 50));
                a.fillRoundRect(0, 0, w - 1, h - 1, 4, 4);
                a.setColor(hov ? Theme.ACCENT_2 : Theme.DARK_BORDER);
                a.drawRoundRect(0, 0, w - 1, h - 1, 4, 4);
            } else if (hov) {
                a.setColor(Theme.ACCENT_2);
                a.fillRect(10, h - 4, Math.max(0, w - 20), 1);
            }
            a.dispose();
            // Bypass UiKit.Button light paint, render JButton text cleanly
            setForeground(textOnly ? (hov ? Theme.WHITE : Theme.DARK_MUTED) : Theme.DARK_TEXT);
            javax.swing.plaf.basic.BasicButtonUI.createUI(this);
            Graphics2D textG = (Graphics2D) g.create();
            textG.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            textG.setFont(getFont());
            textG.setColor(getForeground());
            FontMetrics fm = textG.getFontMetrics();
            String t = getText();
            textG.drawString(t, (w - fm.stringWidth(t)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            textG.dispose();
        }
    }

    private static JPanel sampleOutput(String label, String source) {
        JPanel p = column(3);
        p.add(UiKit.mono(label, 10, true, Theme.SUBTLE));
        JTextArea a = area(source, false, 13);
        a.setFont(Theme.mono(13, Font.PLAIN));
        a.setBackground(Theme.BG_ALT);
        a.setForeground(Theme.INK);
        a.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 2, 0, 0, Theme.BORDER_STRONG),
                new EmptyBorder(8, 10, 8, 10)));
        a.setPreferredSize(new Dimension(240, Math.max(38, source.split("\n", -1).length * 18 + 18)));
        p.add(a);
        return p;
    }

    private void evaluate(CodingProblem p, ProgrammingLanguage language, CodeEditor editor, JTextArea output,
                          JButton run, JButton submit, JComboBox<ProgrammingLanguage> languagePicker,
                          Runnable saveNow, boolean full) {
        if (!allowed() || !run.isEnabled()) return;
        if (full && auth.requireUser().role() != Role.USER) {
            warn("Only Student / User accounts can submit. Coaches and administrators can Run Samples.");
            return;
        }
        String source = editor.getCode();
        saveNow.run();
        run.setEnabled(false);
        submit.setEnabled(false);
        languagePicker.setEnabled(false);
        output.setForeground(Theme.DARK_MUTED);
        output.setText(full ? "Submitting " + language.displayName() + "..." : "Running " + language.displayName() + " samples...");
        new SwingWorker<JudgeResult, Void>() {
            @Override protected JudgeResult doInBackground() {
                return full ? service.submit(p.id(), source, language).result() : service.runSamples(p.id(), source, language);
            }
            @Override protected void done() {
                if (!auth.isActive(login)) { onSessionExpired.run(); return; }
                run.setEnabled(true);
                submit.setEnabled(true);
                languagePicker.setEnabled(true);
                try {
                    JudgeResult result = get();
                    output.setForeground(result.verdict() == Verdict.ACCEPTED ? new Color(98, 204, 146) : new Color(240, 106, 118));
                    output.setText(language.displayName() + "   |   " + result.verdict().displayName() + "   |   "
                            + result.passed() + " / " + result.total() + " cases passed\n"
                            + "Total judge time: " + result.runtimeMillis() + " ms\n" + result.message()
                            + (full ? "\nSubmission saved to your history." : "\nUse Submit to run hidden tests."));
                } catch (Exception ex) {
                    output.setForeground(new Color(240, 106, 118));
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    output.setText("Could not run: " + cause.getMessage());
                }
            }
        }.execute();
    }

    /** Monospaced editable source with undo/redo, tab indentation, and a live line-number gutter. */
    private static final class CodeEditor extends JPanel {
        private final JTextArea code;

        CodeEditor(String start) {
            super(new BorderLayout());
            setOpaque(false);
            code = new JTextArea(start);
            code.setName("codeEditor");
            code.setFont(Theme.mono(14, Font.PLAIN));
            code.setForeground(Theme.DARK_TEXT);
            code.setBackground(Theme.DARK_SURFACE);
            code.setSelectionColor(new Color(184, 82, 36, 95));
            code.setSelectedTextColor(Theme.WHITE);
            code.setCaretColor(Theme.ACCENT_2);
            code.setTabSize(4);
            code.setLineWrap(false);
            code.setBorder(new EmptyBorder(12, 10, 12, 12));

            UndoManager undo = new UndoManager();
            code.getDocument().addUndoableEditListener(undo);
            code.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
            code.getActionMap().put("undo", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { if (undo.canUndo()) undo.undo(); }
            });
            code.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "redo");
            code.getActionMap().put("redo", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { if (undo.canRedo()) undo.redo(); }
            });

            JTextArea numbers = new JTextArea("1");
            numbers.setFont(code.getFont());
            numbers.setEditable(false);
            numbers.setForeground(new Color(102, 108, 122));
            numbers.setBackground(Theme.DARK_ALT);
            numbers.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.DARK_BORDER),
                    new EmptyBorder(12, 10, 12, 10)));
            numbers.setFocusable(false);
            numbers.setHighlighter(null);

            Runnable updateLines = () -> {
                int lines = Math.max(1, code.getLineCount());
                if (lines > 5000) return;
                StringBuilder b = new StringBuilder();
                for (int i = 1; i <= lines; i++) b.append(i).append('\n');
                numbers.setText(b.toString());
            };
            onChange(code, updateLines);
            updateLines.run();

            JScrollPane pane = new JScrollPane(code);
            pane.setBorder(null);
            pane.setRowHeaderView(numbers);
            pane.getViewport().setBackground(code.getBackground());
            UiKit.styleScrollBar(pane.getVerticalScrollBar(), Theme.DARK_SURFACE, Theme.DARK_BORDER);
            add(pane, BorderLayout.CENTER);
            setMinimumSize(new Dimension(250, 240));
        }

        public JTextArea text() { return code; }
        public String getCode() { return code.getText(); }
        public void setCode(String source) { code.setText(source); code.setCaretPosition(0); }
    }

    // =========================================================================
    // SUBMISSION HISTORY & DETAIL DIALOG
    // =========================================================================
    public void openMySubmissions() {
        if (!allowed()) return;
        List<Submission> history = service.mySubmissions();
        DefaultTableModel m = model("Date", "Problem", "Language", "Verdict", "Tests", "Duration");
        for (Submission s : history) {
            String title;
            try { title = service.findVisible(s.problemId()).title(); }
            catch (AuthException archived) { title = s.problemId() + " (archived)"; }
            m.addRow(new Object[]{WHEN.format(s.createdAt()), title, s.language().displayName(),
                    s.result().verdict().displayName(), s.result().passed() + " / " + s.result().total(),
                    s.result().runtimeMillis() + " ms"});
        }
        JTable t = table(m);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) l.setBackground(r % 2 == 0 ? Theme.PANEL : Theme.BG);
                String s = String.valueOf(val);
                if (c == 0 || c == 5) { l.setFont(Theme.mono(12, Font.PLAIN)); l.setForeground(Theme.MUTED); }
                else if (c == 1) { l.setFont(Theme.font(14, Font.BOLD)); l.setForeground(Theme.INK); }
                else if (c == 2) { l.setFont(Theme.mono(12, Font.BOLD)); l.setForeground(Theme.CYAN); }
                else if (c == 3) {
                    boolean ok = "Accepted".equalsIgnoreCase(s);
                    l.setFont(Theme.mono(12, Font.BOLD));
                    l.setForeground(ok ? Theme.SUCCESS : Theme.ERROR);
                } else { l.setFont(Theme.mono(12, Font.BOLD)); l.setForeground(Theme.INK); }
                return l;
            }
        });

        JPanel view = new JPanel(new BorderLayout(0, 14));
        view.setOpaque(false);
        view.add(scroll(t), BorderLayout.CENTER);
        JPanel buttons = row(10);
        buttons.add(button("View selected submission", UiKit.Button.Style.PRIMARY, () -> {
            int selected = t.getSelectedRow();
            if (selected < 0) { warn("Select a submission first."); return; }
            Submission s = history.get(t.convertRowIndexToModel(selected));
            openSubmissionDialog(s);
        }));
        buttons.add(button("Browse problems", UiKit.Button.Style.SECONDARY, this::openCatalog));
        view.add(buttons, BorderLayout.SOUTH);

        show("history", page("AQU CODING  /  MY ACTIVITY", "Submission history",
                "Every attempt is stored locally for your University ID. Select a row to inspect source code.",
                view, UiKit.mono(history.size() + " RECORDED ATTEMPTS", 11, true, Theme.MUTED)));
    }

    private void openSubmissionDialog(Submission record) {
        if (!allowed()) return;
        Submission current = service.submissionDetails(record.id()).orElse(null);
        if (current == null) { warn("You do not have permission to view this submission."); return; }
        JDialog dialog = new JDialog(frame, "Submission  ·  " + current.result().verdict().displayName(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(840, 660);
        dialog.setLocationRelativeTo(frame);
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BG);
        content.setBorder(new EmptyBorder(22, 24, 20, 24));

        JPanel header = column(4);
        header.add(UiKit.mono("PROBLEM: " + current.problemId() + "  ·  " + current.language().displayName() + "  ·  ID: " + current.studentId(), 11, true, Theme.CYAN));
        header.add(UiKit.space(4));
        header.add(UiKit.serif(current.result().verdict().displayName() + "  (" + current.result().passed() + "/" + current.result().total() + " tests)",
                24, true, current.result().verdict() == Verdict.ACCEPTED ? Theme.SUCCESS : Theme.ERROR));
        header.add(UiKit.space(4));
        header.add(UiKit.mono(WHEN.format(current.createdAt()) + "  ·  " + current.result().runtimeMillis() + " ms", 11, false, Theme.MUTED));
        content.add(header, BorderLayout.NORTH);

        JTextArea source = new JTextArea(current.sourceCode());
        source.setEditable(false);
        source.setLineWrap(false);
        source.setFont(Theme.mono(13, Font.PLAIN));
        source.setBackground(Theme.DARK_SURFACE);
        source.setForeground(Theme.DARK_TEXT);
        source.setBorder(new EmptyBorder(14, 16, 14, 16));

        JTextArea judgeMsg = new JTextArea(current.result().message());
        judgeMsg.setEditable(false);
        judgeMsg.setLineWrap(true);
        judgeMsg.setWrapStyleWord(true);
        judgeMsg.setFont(Theme.mono(12, Font.PLAIN));
        judgeMsg.setBackground(Theme.PANEL);
        judgeMsg.setForeground(Theme.INK);
        judgeMsg.setBorder(new EmptyBorder(12, 14, 12, 14));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, darkScroll(source), scroll(judgeMsg));
        split.setResizeWeight(.76);
        split.setDividerSize(8);
        UiKit.styleSplit(split, false);
        content.add(split, BorderLayout.CENTER);
        content.add(button("Close", UiKit.Button.Style.SECONDARY, dialog::dispose), BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    // =========================================================================
    // LEADERBOARD
    // =========================================================================
    public void openLeaderboard() {
        if (!allowed()) return;
        List<ProgressSummary> scores = service.leaderboard();
        DefaultTableModel m = model("Rank", "Student Name", "Solved", "Submissions", "XP");
        int index = 1;
        for (ProgressSummary s : scores) m.addRow(new Object[]{index++, s.studentName(), s.solved(), s.submissions(), s.xp()});
        JTable t = table(m);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) l.setBackground(r % 2 == 0 ? Theme.PANEL : Theme.BG);
                if (c == 0) {
                    int rank = val instanceof Integer n ? n : 99;
                    l.setFont(Theme.mono(13, Font.BOLD));
                    l.setForeground(rank <= 3 ? Theme.ACCENT : Theme.MUTED);
                } else if (c == 1) { l.setFont(Theme.font(14, Font.BOLD)); l.setForeground(Theme.INK); }
                else if (c == 4) { l.setFont(Theme.mono(14, Font.BOLD)); l.setForeground(Theme.CYAN); }
                else { l.setFont(Theme.mono(13, Font.PLAIN)); l.setForeground(Theme.MUTED); }
                return l;
            }
        });

        JPanel view = new JPanel(new BorderLayout(0, 14));
        view.setOpaque(false);
        view.add(scroll(t), BorderLayout.CENTER);
        view.add(button("Back to dashboard", UiKit.Button.Style.SECONDARY, this::openHome), BorderLayout.SOUTH);
        show("ranks", page("AQU CODING  /  COMMUNITY", "Leaderboard",
                "Ranked by XP; equal scores are ordered by student name (Easy 10 · Medium 30 · Hard 70).",
                view, UiKit.mono(scores.size() + " RANKED LEARNERS", 11, true, Theme.MUTED)));
    }

    // =========================================================================
    // COACH & ADMIN STUDIO + AUTHORING + SUBMISSION REVIEW
    // =========================================================================
    public void openStudio() {
        if (!allowed()) return;
        List<CodingProblem> managed;
        try { managed = service.editableProblems(); } catch (Exception ex) { error(ex); return; }
        DefaultTableModel m = model("Problem ID", "Title", "Difficulty", "Published", "Author");
        for (CodingProblem p : managed) m.addRow(new Object[]{p.id(), p.title(), p.difficulty().name(), p.published() ? "Yes" : "No", p.authorId()});
        JTable t = table(m);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) l.setBackground(r % 2 == 0 ? Theme.PANEL : Theme.BG);
                String s = String.valueOf(val);
                if (c == 0) { l.setFont(Theme.mono(13, Font.BOLD)); l.setForeground(Theme.CYAN); }
                else if (c == 1) { l.setFont(Theme.font(14, Font.BOLD)); l.setForeground(Theme.INK); }
                else if (c == 2) { l.setFont(Theme.mono(11, Font.BOLD)); l.setForeground(difficultyColor(s)); }
                else if (c == 3) { l.setFont(Theme.mono(12, Font.BOLD)); l.setForeground("Yes".equals(s) ? Theme.SUCCESS : Theme.SUBTLE); }
                else { l.setFont(Theme.mono(12, Font.PLAIN)); l.setForeground(Theme.MUTED); }
                return l;
            }
        });

        JPanel view = new JPanel(new BorderLayout(0, 14));
        view.setOpaque(false);
        view.add(scroll(t), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        buttons.setOpaque(false);
        buttons.add(button("+ New problem", UiKit.Button.Style.PRIMARY, () -> openProblemEditor(null)));
        buttons.add(button("Edit", UiKit.Button.Style.SECONDARY, () -> {
            CodingProblem p = selection(t, managed);
            if (p != null) openProblemEditor(p);
        }));
        buttons.add(button("Publish / Archive", UiKit.Button.Style.SECONDARY, () -> {
            CodingProblem p = selection(t, managed);
            if (p == null) return;
            boolean next = !p.published();
            int answer = JOptionPane.showConfirmDialog(frame,
                    (next ? "Publish" : "Archive") + " problem ‘" + p.title() + "’?",
                    "Confirm visibility", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
            try { service.setPublished(p.id(), next); openStudio(); } catch (Exception ex) { error(ex); }
        }));
        buttons.add(button("Review submissions", UiKit.Button.Style.SECONDARY, this::openReviews));
        view.add(buttons, BorderLayout.SOUTH);

        show("studio", page("AQU CODING  /  AUTHOR TOOLS", "Coach & Admin Studio",
                "Create challenges, update tests, and control publishing. Administrators manage all problems.",
                view, UiKit.mono(managed.size() + " EDITABLE PROBLEMS", 11, true, Theme.MUTED)));
    }

    private CodingProblem selection(JTable t, List<CodingProblem> current) {
        int selected = t.getSelectedRow();
        if (selected < 0) { warn("Select a problem first."); return null; }
        return current.get(t.convertRowIndexToModel(selected));
    }

    public void openReviews() {
        if (!allowed()) return;
        List<Submission> records;
        try { records = service.reviewSubmissions(); } catch (Exception ex) { error(ex); return; }
        DefaultTableModel m = model("Submitted", "Student ID", "Problem ID", "Result", "Tests");
        for (Submission s : records) m.addRow(new Object[]{WHEN.format(s.createdAt()), s.studentId(), s.problemId(),
                s.result().verdict().displayName(), s.result().passed() + " / " + s.result().total()});
        JTable t = table(m);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) l.setBackground(r % 2 == 0 ? Theme.PANEL : Theme.BG);
                if (c == 3) {
                    l.setFont(Theme.mono(12, Font.BOLD));
                    l.setForeground("Accepted".equalsIgnoreCase(String.valueOf(val)) ? Theme.SUCCESS : Theme.ERROR);
                } else if (c == 1 || c == 2) {
                    l.setFont(Theme.mono(12, Font.BOLD));
                    l.setForeground(Theme.INK);
                } else {
                    l.setFont(Theme.mono(12, Font.PLAIN));
                    l.setForeground(Theme.MUTED);
                }
                return l;
            }
        });

        JPanel view = new JPanel(new BorderLayout(0, 14));
        view.setOpaque(false);
        view.add(scroll(t), BorderLayout.CENTER);
        JPanel actions = row(10);
        actions.add(button("Inspect solution", UiKit.Button.Style.PRIMARY, () -> {
            int selected = t.getSelectedRow();
            if (selected < 0) { warn("Select a submission first."); return; }
            openSubmissionDialog(records.get(t.convertRowIndexToModel(selected)));
        }));
        actions.add(button("Back to studio", UiKit.Button.Style.SECONDARY, this::openStudio));
        view.add(actions, BorderLayout.SOUTH);

        show("studio", page("AQU CODING  /  COACHING", "Review student submissions",
                "Coaches see submissions only to their own problems; administrators see all.",
                view, UiKit.mono(records.size() + " SUBMISSIONS", 11, true, Theme.MUTED)));
    }

    private void openProblemEditor(CodingProblem original) {
        if (!allowed()) return;
        try {
            if (original != null && !service.editableProblems().contains(original)) throw new AuthException("You cannot edit this problem.");
            if (original == null) service.editableProblems();
        } catch (Exception ex) { error(ex); return; }

        JPanel form = column(10);
        form.setBorder(new EmptyBorder(4, 0, 16, 4));

        // 3-column metadata row instead of tall vertical stack
        JPanel metaRow = new JPanel(new GridBagLayout());
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        GridBagConstraints mc = new GridBagConstraints();
        mc.gridy = 0; mc.fill = GridBagConstraints.HORIZONTAL; mc.insets = new Insets(0, 0, 0, 12);

        JTextField title = input(original == null ? "" : original.title(), "e.g. Balanced Parentheses");
        JTextField topic = input(original == null ? "" : original.topic(), "e.g. Stacks");
        JComboBox<Difficulty> level = new JComboBox<>(Difficulty.values());
        UiKit.styleCombo(level, false);
        level.setPreferredSize(new Dimension(140, 38));
        if (original != null) level.setSelectedItem(original.difficulty());

        mc.gridx = 0; mc.weightx = 0.50;
        metaRow.add(labeledControl("TITLE", title), mc);
        mc.gridx = 1; mc.weightx = 0.30;
        metaRow.add(labeledControl("TOPIC", topic), mc);
        mc.gridx = 2; mc.weightx = 0.20; mc.insets = new Insets(0, 0, 0, 0);
        metaRow.add(labeledControl("DIFFICULTY", level), mc);
        form.add(metaRow);
        form.add(UiKit.space(10));

        JTextArea description = area(original == null ? "" : original.statement(), true, 14);
        description.setBackground(Theme.INPUT);
        JScrollPane statementScroll = scroll(description);
        statementScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_STRONG));
        statementScroll.setPreferredSize(new Dimension(500, 108));
        form.add(UiKit.mono("DESCRIPTION / INPUT & OUTPUT FORMAT", 11, true, Theme.CYAN));
        form.add(UiKit.space(4));
        form.add(statementScroll);
        form.add(UiKit.space(10));
        JTextArea constraints = area(original == null ? "" : original.constraints(), true, 14);
        constraints.setBackground(Theme.INPUT);
        JScrollPane constraintScroll = scroll(constraints);
        constraintScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_STRONG));
        constraintScroll.setPreferredSize(new Dimension(500, 80));
        form.add(UiKit.mono("INPUT CONSTRAINTS  (REQUIRED)", 11, true, Theme.CYAN));
        form.add(UiKit.space(4));
        form.add(constraintScroll);
        form.add(UiKit.space(10));

        JTextArea starter = new JTextArea(original == null
                ? "import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n    }\n}\n"
                : original.starterCode());
        starter.setFont(Theme.mono(13, Font.PLAIN));
        starter.setBackground(Theme.DARK_SURFACE);
        starter.setForeground(Theme.DARK_TEXT);
        starter.setCaretColor(Theme.ACCENT_2);
        starter.setLineWrap(false);
        starter.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane starterScroll = darkScroll(starter);
        starterScroll.setPreferredSize(new Dimension(500, 122));
        form.add(UiKit.mono("JAVA STARTER CODE  (C++ / PYTHON TEMPLATES ARE GENERATED)", 11, true, Theme.CYAN));
        form.add(UiKit.space(4));
        form.add(starterScroll);
        form.add(UiKit.space(12));

        form.add(UiKit.mono("TEST CASES  ·  AT LEAST 1 PUBLIC AND 1 HIDDEN", 11, true, Theme.ACCENT));
        form.add(UiKit.space(4));
        DefaultTableModel m = model("Visibility", "Input preview", "Expected output");
        List<TestCase> cases = new ArrayList<>();
        if (original != null) cases.addAll(original.tests());
        Runnable refresh = () -> {
            m.setRowCount(0);
            for (TestCase tc : cases) m.addRow(new Object[]{tc.sample() ? "Sample" : "Hidden",
                    truncate(tc.input().replace('\n', ' '), 35), truncate(tc.expected().replace('\n', ' '), 35)});
        };
        refresh.run();
        JTable t = table(m);
        JScrollPane tableScroll = scroll(t);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        tableScroll.setPreferredSize(new Dimension(500, 112));
        form.add(tableScroll);
        form.add(UiKit.space(8));

        JPanel caseButtons = row(9);
        caseButtons.add(button("+ Add case", UiKit.Button.Style.SECONDARY, () -> {
            TestCase next = editTestCase(null);
            if (next != null) { cases.add(next); refresh.run(); }
        }));
        caseButtons.add(button("Edit case", UiKit.Button.Style.SECONDARY, () -> {
            int selected = t.getSelectedRow();
            if (selected < 0) { warn("Select a test case."); return; }
            int i = t.convertRowIndexToModel(selected);
            TestCase next = editTestCase(cases.get(i));
            if (next != null) { cases.set(i, next); refresh.run(); }
        }));
        caseButtons.add(button("Remove case", UiKit.Button.Style.SUBTLE, () -> {
            int selected = t.getSelectedRow();
            if (selected < 0) { warn("Select a test case."); return; }
            cases.remove(t.convertRowIndexToModel(selected));
            refresh.run();
        }));
        form.add(caseButtons);
        form.add(UiKit.space(12));
        form.add(UiKit.separator());
        form.add(UiKit.space(10));

        JPanel actions = row(10);
        actions.add(button(original == null ? "Publish problem  →" : "Save changes  →", UiKit.Button.Style.PRIMARY, () -> {
            try {
                String fullDescription = CodingProblem.describe(description.getText(), constraints.getText());
                if (original == null) service.create(title.getText(), topic.getText(), (Difficulty) level.getSelectedItem(),
                        fullDescription, starter.getText(), cases);
                else service.edit(original.id(), title.getText(), topic.getText(), (Difficulty) level.getSelectedItem(),
                        fullDescription, starter.getText(), cases);
                openStudio();
            } catch (Exception ex) { error(ex); }
        }));
        actions.add(button("Cancel", UiKit.Button.Style.SECONDARY, this::openStudio));
        form.add(actions);

        show("studio", page("AQU CODING  /  CHALLENGE AUTHORING",
                original == null ? "Create a new problem" : "Edit: " + original.title(),
                "Specify real tests. Sample inputs are visible; hidden cases stay inside the judge.",
                UiKit.scroll(form), null));
    }

    private static JPanel labeledControl(String label, JComponent control) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(UiKit.mono(label, 11, true, Theme.CYAN), BorderLayout.NORTH);
        p.add(control, BorderLayout.CENTER);
        return p;
    }

    private TestCase editTestCase(TestCase previous) {
        JDialog dialog = new JDialog(frame, previous == null ? "New test case" : "Edit test case", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(620, 540);
        dialog.setLocationRelativeTo(frame);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.BG);
        content.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel fields = column(8);
        fields.add(UiKit.mono("TEST INPUT (STDIN)", 11, true, Theme.CYAN));
        JTextArea stdin = area(previous == null ? "" : previous.input(), true, 13);
        stdin.setFont(Theme.mono(13, Font.PLAIN));
        JScrollPane scIn = scroll(stdin);
        scIn.setBorder(BorderFactory.createLineBorder(Theme.BORDER_STRONG));
        scIn.setPreferredSize(new Dimension(550, 130));
        fields.add(scIn);
        fields.add(UiKit.space(10));

        fields.add(UiKit.mono("EXPECTED OUTPUT (STDOUT)", 11, true, Theme.CYAN));
        JTextArea expected = area(previous == null ? "" : previous.expected(), true, 13);
        expected.setFont(Theme.mono(13, Font.PLAIN));
        JScrollPane scOut = scroll(expected);
        scOut.setBorder(BorderFactory.createLineBorder(Theme.BORDER_STRONG));
        scOut.setPreferredSize(new Dimension(550, 130));
        fields.add(scOut);

        JCheckBox sample = new JCheckBox("Show this test to students (public sample)", previous == null || previous.sample());
        sample.setOpaque(false);
        sample.setForeground(Theme.INK);
        sample.setFont(Theme.font(13, Font.BOLD));
        fields.add(UiKit.space(10));
        fields.add(sample);
        content.add(fields, BorderLayout.CENTER);

        final TestCase[] result = new TestCase[1];
        JPanel actions = row(10);
        actions.add(button("Save test case", UiKit.Button.Style.PRIMARY, () -> {
            try { result[0] = new TestCase(stdin.getText(), expected.getText(), sample.isSelected()); dialog.dispose(); }
            catch (Exception ex) { warn(ex.getMessage()); }
        }));
        actions.add(button("Cancel", UiKit.Button.Style.SECONDARY, dialog::dispose));
        content.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setVisible(true);
        return result[0];
    }
}
