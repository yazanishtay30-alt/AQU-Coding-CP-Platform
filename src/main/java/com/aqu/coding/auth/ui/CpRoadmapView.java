package com.aqu.coding.auth.ui;

import com.aqu.coding.auth.cp.*;
import com.aqu.coding.auth.learning.LearningService;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.geom.*;
import java.net.URI;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Interactive Competitive Programming Journey:
 * Cartographic branching dependency roadmap on the left + editorial study folio on the right.
 */
public final class CpRoadmapView extends JPanel {
    private final JFrame frame;
    private final CpLearningService cpService;
    private final LearningService learningService;
    private final Consumer<String> openInternalProblem;

    private final List<CpTopic> allTopics;
    private final Map<String, CpTopic> byId = new LinkedHashMap<>();
    private Map<String, CpTopicProgress> progressMap = Map.of();
    private Set<String> platformSolved = Set.of();
    private CpRecommendation.Plan currentPlan;

    private String selectedTopicId;
    private String hoveredTopicId;
    private CpLevel levelFilter; // null means all levels visible on map
    private String searchQuery = "";
    private String statusFilter = "All";
    private boolean showRecommendationBanner;

    private final RoadmapCanvas canvas;
    private final JScrollPane canvasScroll;
    private final JPanel detailHost = new JPanel(new BorderLayout());
    private final JPanel levelBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JLabel journeySummary = UiKit.mono("", 11, true, Theme.MUTED);

    public CpRoadmapView(JFrame frame, CpLearningService cpService, LearningService learningService,
                         Consumer<String> openInternalProblem) {
        this.frame = Objects.requireNonNull(frame);
        this.cpService = Objects.requireNonNull(cpService);
        this.learningService = Objects.requireNonNull(learningService);
        this.openInternalProblem = Objects.requireNonNull(openInternalProblem);
        this.allTopics = cpService.allTopics();
        for (CpTopic t : allTopics) byId.put(t.id(), t);

        setOpaque(false);
        setLayout(new BorderLayout(0, 0));

        this.canvas = new RoadmapCanvas();
        this.canvasScroll = new JScrollPane(canvas);
        this.canvasScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        this.canvasScroll.getViewport().setBackground(Theme.BG);
        UiKit.styleScrollBar(this.canvasScroll.getVerticalScrollBar(), Theme.BG, Theme.BORDER_STRONG);
        UiKit.styleScrollBar(this.canvasScroll.getHorizontalScrollBar(), Theme.BG, Theme.BORDER_STRONG);

        refreshData();
        if (currentPlan != null && currentPlan.topPick() != null) {
            selectedTopicId = currentPlan.topPick().topic().id();
        } else if (!allTopics.isEmpty()) {
            selectedTopicId = allTopics.get(0).id();
        }

        add(buildExpeditionHeader(), BorderLayout.NORTH);

        detailHost.setOpaque(true);
        detailHost.setBackground(Theme.PANEL);
        detailHost.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        detailHost.setMinimumSize(new Dimension(340, 300));
        canvasScroll.setMinimumSize(new Dimension(420, 300));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, canvasScroll, detailHost);
        split.setContinuousLayout(true);
        split.setResizeWeight(0.56);
        split.setDividerSize(9);
        UiKit.styleSplit(split, false);
        add(split, BorderLayout.CENTER);

        rebuildLevelBar();
        renderDetail();
        SwingUtilities.invokeLater(() -> {
            if (split.isShowing()) split.setDividerLocation(0.56);
        });
    }

    private void refreshData() {
        progressMap = cpService.progressMap();
        platformSolved = learningService.solvedProblemIds();
        currentPlan = cpService.recommendNext();
        if (currentPlan != null) {
            journeySummary.setText(currentPlan.completedTopics() + " / " + currentPlan.totalTopics()
                    + " TOPICS  ·  " + currentPlan.solvedProblems() + " PROBLEMS SOLVED");
        }
    }

    private JPanel buildExpeditionHeader() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(14, 24, 10, 24));

        // Top row: Title + Recommendation Compass CTA
        JPanel top = new JPanel(new BorderLayout(16, 0));
        top.setOpaque(false);

        JPanel titles = UiKit.vertical(2);
        titles.add(UiKit.mono("COMPETITIVE PROGRAMMING  /  SKILL EXPEDITION", 10, true, Theme.ACCENT));
        titles.add(UiKit.space(3));
        titles.add(UiKit.serif("Structured Learning Path", 25, true, Theme.INK));
        top.add(titles, BorderLayout.WEST);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightActions.setOpaque(false);
        rightActions.add(journeySummary);
        UiKit.Button nextBtn = new UiKit.Button("What should I learn next?", UiKit.Button.Style.PRIMARY);
        nextBtn.setFont(Theme.font(13, Font.BOLD));
        nextBtn.setBorder(new EmptyBorder(9, 16, 9, 16));
        nextBtn.addActionListener(e -> triggerWhatNext());
        rightActions.add(nextBtn);
        top.add(rightActions, BorderLayout.EAST);
        wrap.add(top, BorderLayout.NORTH);

        // Bottom filter & level milestone strip
        JPanel controls = new JPanel(new BorderLayout(14, 0));
        controls.setOpaque(false);
        levelBar.setOpaque(false);
        controls.add(levelBar, BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        UiKit.HintTextField search = new UiKit.HintTextField("Filter topics...");
        search.setFont(Theme.font(12, Font.PLAIN));
        search.setBackground(Theme.INPUT);
        search.setForeground(Theme.INK);
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_STRONG),
                new EmptyBorder(5, 10, 5, 10)));
        search.setPreferredSize(new Dimension(175, 32));
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applySearch(search.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { applySearch(search.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { applySearch(search.getText()); }
        });

        JComboBox<String> statusBox = new JComboBox<>(new String[]{"All", "Ready", "In Progress", "Completed"});
        UiKit.styleCombo(statusBox, false);
        statusBox.setPreferredSize(new Dimension(122, 32));
        statusBox.addActionListener(e -> {
            statusFilter = Objects.toString(statusBox.getSelectedItem(), "All");
            canvas.repaint();
        });

        filters.add(search);
        filters.add(statusBox);
        controls.add(filters, BorderLayout.EAST);
        wrap.add(controls, BorderLayout.SOUTH);
        return wrap;
    }

    private void applySearch(String text) {
        searchQuery = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        canvas.repaint();
    }

    private void rebuildLevelBar() {
        levelBar.removeAll();
        levelBar.add(levelChip(null, "All Levels (" + allTopics.size() + ")"));
        for (CpLevel lvl : CpLevel.values()) {
            long total = allTopics.stream().filter(t -> t.level() == lvl).count();
            long done = allTopics.stream()
                    .filter(t -> t.level() == lvl)
                    .filter(t -> progressMap.getOrDefault(t.id(), CpTopicProgress.empty()).status().isDone())
                    .count();
            levelBar.add(levelChip(lvl, lvl.shortTitle() + " · " + done + "/" + total));
        }
        levelBar.revalidate();
        levelBar.repaint();
    }

    private JButton levelChip(CpLevel level, String label) {
        boolean active = Objects.equals(levelFilter, level);
        JButton b = new JButton(label) {
            private boolean hovered;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D) g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                if (active) {
                    a.setColor(Theme.INK);
                    a.fillRoundRect(0, 0, w - 1, h - 1, 3, 3);
                } else {
                    a.setColor(hovered ? Theme.BG_ALT : Theme.PANEL);
                    a.fillRoundRect(0, 0, w - 1, h - 1, 3, 3);
                    a.setColor(Theme.BORDER_STRONG);
                    a.drawRoundRect(0, 0, w - 1, h - 1, 3, 3);
                }
                a.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.mono(11, Font.BOLD));
        b.setForeground(active ? Theme.WHITE : Theme.INK);
        b.setBorder(new EmptyBorder(6, 10, 6, 10));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            levelFilter = level;
            rebuildLevelBar();
            canvas.relayout();
            if (level != null) {
                allTopics.stream().filter(t -> t.level() == level).findFirst()
                        .ifPresent(t -> selectTopic(t.id(), true));
            }
        });
        return b;
    }

    private void triggerWhatNext() {
        refreshData();
        showRecommendationBanner = true;
        if (currentPlan != null && currentPlan.topPick() != null) {
            CpTopic target = currentPlan.topPick().topic();
            if (levelFilter != null && levelFilter != target.level()) {
                levelFilter = null;
                rebuildLevelBar();
                canvas.relayout();
            }
            selectTopic(target.id(), true);
        } else {
            renderDetail();
        }
    }

    private void selectTopic(String topicId, boolean scrollIntoView) {
        if (!byId.containsKey(topicId)) return;
        selectedTopicId = topicId;
        if (scrollIntoView) {
            Rectangle r = canvas.boundsOf(topicId);
            if (r != null) {
                Rectangle padded = new Rectangle(Math.max(0, r.x - 40), Math.max(0, r.y - 50), r.width + 80, r.height + 100);
                canvas.scrollRectToVisible(padded);
            }
        }
        canvas.repaint();
        renderDetail();
    }

    // =========================================================================
    // LEFT: INTERACTIVE CARTOGRAPHIC DEPENDENCY ROADMAP CANVAS
    // =========================================================================
    private final class RoadmapCanvas extends JPanel {
        private static final int SPINE_W = 148;
        private static final int NODE_W = 152;
        private static final int NODE_H = 54;
        private static final int COL_GAP = 16;
        private static final int ROW_GAP = 26;
        private static final int TOP_PAD = 24;
        private static final int LEVEL_PAD_Y = 22;

        private final Map<String, Rectangle> nodeRects = new LinkedHashMap<>();
        private final List<LevelBand> levelBands = new ArrayList<>();
        private int totalHeight = 900;
        private int totalWidth = SPINE_W + 4 * NODE_W + 3 * COL_GAP + 48;

        private record LevelBand(CpLevel level, int y, int height, int done, int total) { }

        RoadmapCanvas() {
            setBackground(Theme.BG);
            setOpaque(true);
            relayout();

            MouseAdapter mouse = new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    String hit = hitTest(e.getPoint());
                    if (!Objects.equals(hit, hoveredTopicId)) {
                        hoveredTopicId = hit;
                        setCursor(hit != null ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                        repaint();
                    }
                }
                @Override public void mouseExited(MouseEvent e) {
                    if (hoveredTopicId != null) {
                        hoveredTopicId = null;
                        setCursor(Cursor.getDefaultCursor());
                        repaint();
                    }
                }
                @Override public void mouseClicked(MouseEvent e) {
                    String hit = hitTest(e.getPoint());
                    if (hit != null) {
                        showRecommendationBanner = (currentPlan != null && currentPlan.topPick() != null
                                && hit.equals(currentPlan.topPick().topic().id()));
                        selectTopic(hit, false);
                    }
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private String hitTest(Point pt) {
            for (var entry : nodeRects.entrySet()) {
                if (entry.getValue().contains(pt)) return entry.getKey();
            }
            return null;
        }

        Rectangle boundsOf(String topicId) {
            return nodeRects.get(topicId);
        }

        void relayout() {
            nodeRects.clear();
            levelBands.clear();

            int y = TOP_PAD;
            for (CpLevel lvl : CpLevel.values()) {
                if (levelFilter != null && levelFilter != lvl) continue;
                List<CpTopic> group = allTopics.stream().filter(t -> t.level() == lvl).toList();
                if (group.isEmpty()) continue;

                // Place nodes across 4 lanes avoiding collisions by advancing row when lane occupied
                int bandStart = y;
                int curRow = 0;
                int[] laneRow = new int[4];
                for (CpTopic t : group) {
                    int lane = Math.max(0, Math.min(3, t.trackLane()));
                    int r = Math.max(curRow, laneRow[lane]);
                    // Keep visual rhythm clean: advance baseline row every 4 items or when lane already filled on current row
                    if (laneRow[lane] > curRow) {
                        curRow = laneRow[lane];
                        r = curRow;
                    }
                    int nx = SPINE_W + 18 + lane * (NODE_W + COL_GAP);
                    // Subtle stagger on odd rows for organic expedition feel
                    if (r % 2 == 1) nx += 8;
                    int ny = bandStart + 18 + r * (NODE_H + ROW_GAP);
                    nodeRects.put(t.id(), new Rectangle(nx, ny, NODE_W, NODE_H));
                    laneRow[lane] = r + 1;
                    // Also nudge curRow forward gently so topics flow in topological order top-to-bottom
                    boolean allLanesUsed = true;
                    for (int lr : laneRow) if (lr <= curRow) allLanesUsed = false;
                    if (allLanesUsed) curRow++;
                }

                int maxBottom = bandStart + 40;
                int done = 0;
                for (CpTopic t : group) {
                    Rectangle rect = nodeRects.get(t.id());
                    if (rect != null) maxBottom = Math.max(maxBottom, rect.y + rect.height);
                    if (progressMap.getOrDefault(t.id(), CpTopicProgress.empty()).status().isDone()) done++;
                }
                int bandH = (maxBottom - bandStart) + LEVEL_PAD_Y;
                levelBands.add(new LevelBand(lvl, bandStart, bandH, done, group.size()));
                y = bandStart + bandH + 14;
            }
            totalHeight = Math.max(600, y + 30);
            setPreferredSize(new Dimension(totalWidth, totalHeight));
            revalidate();
            repaint();
        }

        private boolean matchesFilter(CpTopic t) {
            if (!searchQuery.isEmpty()) {
                String hay = (t.code() + " " + t.name() + " " + t.shortExplanation()).toLowerCase(Locale.ROOT);
                if (!hay.contains(searchQuery)) return false;
            }
            CpTopicProgress tp = progressMap.getOrDefault(t.id(), CpTopicProgress.empty());
            return switch (statusFilter) {
                case "Ready" -> !tp.status().isDone() && cpService.arePrerequisitesMet(t, progressMap);
                case "In Progress" -> tp.status() == TopicStatus.LEARNING || tp.status() == TopicStatus.PRACTICING;
                case "Completed" -> tp.status().isDone();
                default -> true;
            };
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = Math.max(getWidth(), totalWidth);
            int h = Math.max(getHeight(), totalHeight);

            // Warm limestone drafting ground + subtle architectural crosshairs
            a.setColor(Theme.BG);
            a.fillRect(0, 0, w, h);
            a.setColor(new Color(211, 204, 189, 90));
            for (int gx = SPINE_W + 18; gx < w; gx += 84) {
                for (int gy = 30; gy < h; gy += 80) {
                    a.drawLine(gx - 3, gy, gx + 3, gy);
                    a.drawLine(gx, gy - 3, gx, gy + 3);
                }
            }

            // Continuous vertical expedition spine
            int spineX = 32;
            a.setColor(Theme.BORDER_STRONG);
            a.drawLine(spineX, 18, spineX, h - 18);

            // Level strata bands
            for (LevelBand band : levelBands) {
                a.setColor(Theme.BG_ALT);
                a.fillRect(SPINE_W, band.y(), w - SPINE_W - 14, 1);

                // Spine station badge
                a.setColor(band.done() == band.total() ? Theme.SUCCESS : Theme.DARK_SURFACE);
                a.fillOval(spineX - 11, band.y() + 14, 22, 22);
                a.setColor(Theme.WHITE);
                a.setFont(Theme.mono(11, Font.BOLD));
                String num = String.valueOf(band.level().order());
                FontMetrics fm = a.getFontMetrics();
                a.drawString(num, spineX - fm.stringWidth(num) / 2, band.y() + 29);

                a.setColor(Theme.INK);
                a.setFont(Theme.serif(15, Font.BOLD));
                a.drawString(band.level().shortTitle(), 52, band.y() + 27);
                a.setColor(Theme.MUTED);
                a.setFont(Theme.mono(10, Font.BOLD));
                a.drawString(band.level().title().toUpperCase(Locale.ROOT), 52, band.y() + 43);
                a.setColor(band.done() > 0 ? Theme.SUCCESS : Theme.SUBTLE);
                a.drawString(band.done() + " / " + band.total() + " DONE", 52, band.y() + 58);
            }

            String focusId = hoveredTopicId != null ? hoveredTopicId : selectedTopicId;
            CpTopic focusTopic = focusId != null ? byId.get(focusId) : null;
            Set<String> focusPre = focusTopic != null ? new HashSet<>(focusTopic.prerequisites()) : Set.of();
            Set<String> focusNext = new HashSet<>();
            if (focusTopic != null) {
                for (CpTopic t : cpService.unlockedNext(focusTopic.id())) focusNext.add(t.id());
            }

            // Pass 1: Non-highlighted dependency curves
            for (CpTopic t : allTopics) {
                Rectangle dst = nodeRects.get(t.id());
                if (dst == null) continue;
                for (String preId : t.prerequisites()) {
                    Rectangle src = nodeRects.get(preId);
                    if (src == null) continue;
                    boolean isUpstream = focusId != null && t.id().equals(focusId);
                    boolean isDownstream = focusId != null && preId.equals(focusId);
                    if (!isUpstream && !isDownstream) {
                        drawEdge(a, src, dst, new Color(188, 180, 165, focusId == null ? 185 : 70), 1.1f, false);
                    }
                }
            }

            // Pass 2: Highlighted upstream (cobalt) and downstream (terracotta) dependency curves
            if (focusId != null) {
                for (CpTopic t : allTopics) {
                    Rectangle dst = nodeRects.get(t.id());
                    if (dst == null) continue;
                    for (String preId : t.prerequisites()) {
                        Rectangle src = nodeRects.get(preId);
                        if (src == null) continue;
                        if (t.id().equals(focusId)) {
                            drawEdge(a, src, dst, Theme.CYAN, 2.2f, true);
                        } else if (preId.equals(focusId)) {
                            drawEdge(a, src, dst, Theme.ACCENT, 2.2f, true);
                        }
                    }
                }
            }

            // Pass 3: Station waypoint nodes
            String recommendedId = currentPlan != null && currentPlan.topPick() != null
                    ? currentPlan.topPick().topic().id() : null;
            for (CpTopic t : allTopics) {
                Rectangle r = nodeRects.get(t.id());
                if (r == null) continue;
                boolean selected = t.id().equals(selectedTopicId);
                boolean hovered = t.id().equals(hoveredTopicId);
                boolean related = focusId == null || selected || hovered || focusPre.contains(t.id()) || focusNext.contains(t.id());
                boolean filtered = matchesFilter(t);
                float alpha = (!filtered ? 0.25f : (related ? 1.0f : 0.56f));
                Composite oldComp = a.getComposite();
                a.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                drawNode(a, t, r, selected, hovered, focusPre.contains(t.id()), focusNext.contains(t.id()),
                        t.id().equals(recommendedId));
                a.setComposite(oldComp);
            }

            a.dispose();
        }

        private void drawEdge(Graphics2D a, Rectangle src, Rectangle dst, Color color, float stroke, boolean arrow) {
            double x1 = src.x + src.width / 2.0;
            double y1 = src.y + src.height;
            double x2 = dst.x + dst.width / 2.0;
            double y2 = dst.y;
            double dy = Math.max(18.0, Math.abs(y2 - y1) * 0.45);
            Path2D path = new Path2D.Double();
            path.moveTo(x1, y1);
            path.curveTo(x1, y1 + dy, x2, y2 - dy, x2, y2);
            a.setColor(color);
            a.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            a.draw(path);

            if (arrow) {
                int ax = (int) Math.round(x2), ay = (int) Math.round(y2) - 1;
                a.fillPolygon(new int[]{ax, ax - 4, ax + 4}, new int[]{ay, ay - 6, ay - 6}, 3);
            }
        }

        private void drawNode(Graphics2D a, CpTopic t, Rectangle r, boolean selected, boolean hovered,
                              boolean isPrereq, boolean isUnlock, boolean isRecommended) {
            CpTopicProgress tp = progressMap.getOrDefault(t.id(), CpTopicProgress.empty());
            TopicStatus status = tp.status();
            boolean unlocked = cpService.arePrerequisitesMet(t, progressMap);
            int solvedCount = cpService.effectiveSolvedProblems(t, tp, platformSolved).size();

            // Waypoint body: clean architectural parchment tag, sharp corners
            Color bg = selected ? Theme.DARK_SURFACE : (hovered ? Theme.BG_ALT : Theme.PANEL);
            Color fg = selected ? Theme.WHITE : Theme.INK;
            Color sub = selected ? Theme.DARK_MUTED : Theme.SUBTLE;
            Color border = selected ? Theme.ACCENT : isPrereq ? Theme.CYAN : isUnlock ? Theme.ACCENT :
                    (hovered ? Theme.INK : Theme.BORDER_STRONG);

            a.setColor(bg);
            a.fillRoundRect(r.x, r.y, r.width, r.height, 4, 4);
            a.setColor(border);
            a.setStroke(new BasicStroke(selected || isPrereq || isUnlock ? 1.8f : 1f));
            a.drawRoundRect(r.x, r.y, r.width, r.height, 4, 4);

            // Status seal on left
            int sx = r.x + 10, sy = r.y + 14, sz = 24;
            drawStatusSeal(a, sx, sy, sz, status, unlocked, selected);

            // Code + problem tally
            a.setFont(Theme.mono(9, Font.BOLD));
            a.setColor(selected ? Theme.ACCENT_2 : Theme.ACCENT);
            a.drawString(t.code(), r.x + 42, r.y + 15);
            String tally = solvedCount + "/" + t.suggestedProblemCount();
            a.setColor(sub);
            FontMetrics mfm = a.getFontMetrics();
            a.drawString(tally, r.x + r.width - mfm.stringWidth(tally) - 8, r.y + 15);

            // Topic name (up to 2 lines cleanly clipped)
            a.setFont(Theme.font(11, Font.BOLD));
            a.setColor(fg);
            drawWrappedTitle(a, t.name(), r.x + 42, r.y + 29, r.width - 49);

            // Recommended beacon tag
            if (isRecommended && !status.isDone()) {
                a.setColor(Theme.ACCENT);
                a.fillRect(r.x + r.width - 36, r.y - 6, 32, 12);
                a.setColor(Theme.WHITE);
                a.setFont(Theme.mono(8, Font.BOLD));
                a.drawString("NEXT", r.x + r.width - 31, r.y + 3);
            }
        }

        private void drawStatusSeal(Graphics2D a, int x, int y, int sz, TopicStatus status, boolean unlocked, boolean selected) {
            if (status == TopicStatus.COMPLETED || status == TopicStatus.MASTERED) {
                a.setColor(Theme.SUCCESS);
                a.fillOval(x, y, sz, sz);
                if (status == TopicStatus.MASTERED) {
                    a.setColor(Theme.ACCENT_2);
                    a.setStroke(new BasicStroke(2f));
                    a.drawOval(x - 2, y - 2, sz + 4, sz + 4);
                }
                a.setColor(Theme.WHITE);
                a.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                a.drawLine(x + 6, y + 12, x + 10, y + 16);
                a.drawLine(x + 10, y + 16, x + 18, y + 8);
            } else if (status == TopicStatus.PRACTICING) {
                a.setColor(selected ? Theme.DARK_ALT : Theme.BG_ALT);
                a.fillOval(x, y, sz, sz);
                a.setColor(Theme.AMBER);
                a.setStroke(new BasicStroke(2.5f));
                a.drawArc(x + 1, y + 1, sz - 2, sz - 2, 90, -270);
                a.fillOval(x + 9, y + 9, 6, 6);
            } else if (status == TopicStatus.LEARNING) {
                a.setColor(selected ? Theme.DARK_ALT : Theme.BG_ALT);
                a.fillOval(x, y, sz, sz);
                a.setColor(Theme.CYAN);
                a.setStroke(new BasicStroke(2.5f));
                a.drawArc(x + 1, y + 1, sz - 2, sz - 2, 90, -180);
                a.fillOval(x + 9, y + 9, 6, 6);
            } else {
                a.setColor(unlocked ? (selected ? Theme.WHITE : Theme.INK) : Theme.SUBTLE);
                a.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0,
                        unlocked ? null : new float[]{3f, 3f}, 0));
                a.drawOval(x + 1, y + 1, sz - 2, sz - 2);
                if (unlocked) {
                    a.fillOval(x + 10, y + 10, 4, 4);
                }
            }
        }

        private void drawWrappedTitle(Graphics2D a, String text, int x, int y, int maxW) {
            FontMetrics fm = a.getFontMetrics();
            if (fm.stringWidth(text) <= maxW) {
                a.drawString(text, x, y + 4);
                return;
            }
            String[] words = text.split("\\s+");
            StringBuilder line1 = new StringBuilder();
            StringBuilder line2 = new StringBuilder();
            for (String w : words) {
                String candidate = line1.isEmpty() ? w : line1 + " " + w;
                if (line2.isEmpty() && fm.stringWidth(candidate) <= maxW) {
                    line1.setLength(0);
                    line1.append(candidate);
                } else {
                    if (!line2.isEmpty()) line2.append(' ');
                    line2.append(w);
                }
            }
            if (line1.isEmpty()) { line1.append(text); line2.setLength(0); }
            a.drawString(clipText(fm, line1.toString(), maxW), x, y);
            if (!line2.isEmpty()) {
                a.drawString(clipText(fm, line2.toString(), maxW), x, y + 13);
            }
        }

        private String clipText(FontMetrics fm, String s, int maxW) {
            if (fm.stringWidth(s) <= maxW) return s;
            String out = s;
            while (out.length() > 1 && fm.stringWidth(out + "…") > maxW) {
                out = out.substring(0, out.length() - 1);
            }
            return out + "…";
        }
    }

    // =========================================================================
    // RIGHT: EDITORIAL TOPIC STUDY FOLIO
    // =========================================================================
    private void renderDetail() {
        detailHost.removeAll();
        if (selectedTopicId == null || !byId.containsKey(selectedTopicId)) {
            detailHost.add(UiKit.centered(UiKit.text("Select any topic on the roadmap to open its study guide.", 14, false, Theme.MUTED), 30), BorderLayout.CENTER);
            detailHost.revalidate();
            detailHost.repaint();
            return;
        }
        CpTopic topic = byId.get(selectedTopicId);
        CpTopicProgress tp = progressMap.getOrDefault(topic.id(), CpTopicProgress.empty());
        Set<String> solved = cpService.effectiveSolvedProblems(topic, tp, platformSolved);
        boolean unlocked = cpService.arePrerequisitesMet(topic, progressMap);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Theme.PANEL);

        // Sticky top header
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(16, 20, 14, 20)));

        JPanel metaRow = new JPanel(new BorderLayout(8, 0));
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.add(UiKit.mono(topic.level().shortTitle().toUpperCase(Locale.ROOT) + "  ·  " + topic.code()
                + "  ·  " + topic.difficultyLabel().toUpperCase(Locale.ROOT)
                + (unlocked ? "" : "  ·  PREREQS PENDING"), 10, true, unlocked ? Theme.ACCENT : Theme.AMBER), BorderLayout.WEST);

        JComboBox<TopicStatus> statusPicker = new JComboBox<>(TopicStatus.values());
        statusPicker.setSelectedItem(tp.status());
        UiKit.styleCombo(statusPicker, false);
        statusPicker.setPreferredSize(new Dimension(134, 30));
        statusPicker.addActionListener(e -> {
            TopicStatus next = (TopicStatus) statusPicker.getSelectedItem();
            if (next != null && next != tp.status()) {
                cpService.setTopicStatus(topic.id(), next);
                refreshData();
                rebuildLevelBar();
                canvas.repaint();
                renderDetail();
            }
        });
        metaRow.add(statusPicker, BorderLayout.EAST);
        top.add(metaRow);
        top.add(UiKit.space(6));

        JLabel title = UiKit.serif(topic.name(), 24, true, Theme.INK);
        top.add(title);
        top.add(UiKit.space(6));

        JTextArea explain = new JTextArea(topic.shortExplanation());
        explain.setEditable(false);
        explain.setLineWrap(true);
        explain.setWrapStyleWord(true);
        explain.setOpaque(false);
        explain.setBorder(null);
        explain.setFont(Theme.font(13, Font.PLAIN));
        explain.setForeground(Theme.MUTED);
        explain.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(explain);
        top.add(UiKit.space(10));

        // Recommendation callout when user asked "What should I learn next?"
        if (showRecommendationBanner && currentPlan != null && currentPlan.topPick() != null) {
            CpRecommendation.Candidate pick = currentPlan.topPick();
            JPanel recBox = new JPanel(new BorderLayout(0, 6)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D a = (Graphics2D) g.create();
                    a.setColor(Theme.BG_ALT);
                    a.fillRect(0, 0, getWidth(), getHeight());
                    a.setColor(Theme.ACCENT);
                    a.fillRect(0, 0, 3, getHeight());
                    a.dispose();
                }
            };
            recBox.setOpaque(false);
            recBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            recBox.setBorder(new EmptyBorder(10, 12, 10, 12));
            recBox.add(UiKit.mono("RECOMMENDED NEXT STEP  ·  " + String.join(" · ", pick.tags()), 10, true, Theme.ACCENT), BorderLayout.NORTH);
            JTextArea reason = new JTextArea(pick.primaryReason());
            reason.setEditable(false);
            reason.setLineWrap(true);
            reason.setWrapStyleWord(true);
            reason.setOpaque(false);
            reason.setBorder(null);
            reason.setFont(Theme.font(12, Font.PLAIN));
            reason.setForeground(Theme.INK);
            recBox.add(reason, BorderLayout.CENTER);
            if (!currentPlan.alternatives().isEmpty()) {
                JPanel alts = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
                alts.setOpaque(false);
                alts.add(UiKit.mono("ALT BRANCHES:", 9, true, Theme.SUBTLE));
                for (CpRecommendation.Candidate alt : currentPlan.alternatives()) {
                    alts.add(branchChip(alt.topic(), alt.topic().code() + " " + alt.topic().name(), false));
                }
                recBox.add(alts, BorderLayout.SOUTH);
            }
            top.add(recBox);
            top.add(UiKit.space(10));
        }

        // Clickable Prerequisite & Unlocks Branch Links
        JPanel branchBar = new JPanel();
        branchBar.setOpaque(false);
        branchBar.setLayout(new BoxLayout(branchBar, BoxLayout.Y_AXIS));
        branchBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        List<CpTopic> prereqs = cpService.prerequisiteTopics(topic);
        if (!prereqs.isEmpty()) {
            JPanel preRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
            preRow.setOpaque(false);
            preRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            preRow.add(UiKit.mono("REQUIRES:", 10, true, Theme.CYAN));
            for (CpTopic p : prereqs) preRow.add(branchChip(p, "← " + p.code() + " " + p.name(), true));
            branchBar.add(preRow);
        }
        List<CpTopic> nextTopics = cpService.unlockedNext(topic.id());
        if (!nextTopics.isEmpty()) {
            JPanel nextRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
            nextRow.setOpaque(false);
            nextRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            nextRow.add(UiKit.mono("UNLOCKS:", 10, true, Theme.ACCENT));
            for (CpTopic n : nextTopics) nextRow.add(branchChip(n, n.code() + " " + n.name() + " →", false));
            branchBar.add(nextRow);
        }
        top.add(branchBar);

        root.add(top, BorderLayout.NORTH);

        // Study Folio Body (Concepts, Resources, Practice Problems, Mistakes, Outcomes)
        JPanel folio = new JPanel();
        folio.setOpaque(false);
        folio.setLayout(new BoxLayout(folio, BoxLayout.Y_AXIS));
        folio.setBorder(new EmptyBorder(16, 20, 24, 20));

        // Progress readout strip
        JPanel counts = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        counts.setOpaque(false);
        counts.setAlignmentX(Component.LEFT_ALIGNMENT);
        counts.add(UiKit.mono("RESOURCES: " + tp.completedResources().size() + "/" + topic.resources().size(), 11, true, Theme.CYAN));
        counts.add(UiKit.mono("PROBLEMS: " + solved.size() + "/" + topic.problems().size()
                + " (TARGET " + topic.suggestedProblemCount() + ")", 11, true,
                solved.size() >= topic.suggestedProblemCount() ? Theme.SUCCESS : Theme.ACCENT));
        folio.add(counts);
        folio.add(UiKit.space(14));

        // 1. Core Concepts
        addSectionTitle(folio, "CORE CONCEPTS TO MASTER");
        for (String concept : topic.coreConcepts()) {
            folio.add(bulletLine("•", concept, Theme.INK));
        }
        folio.add(UiKit.space(14));

        // 2. Recommended Learning Resources (Checkable + Direct External Links)
        addSectionTitle(folio, "CURATED LEARNING RESOURCES");
        for (CpResource res : topic.resources()) {
            boolean done = tp.completedResources().contains(res.id());
            folio.add(resourceRow(topic.id(), res, done));
            folio.add(UiKit.space(8));
        }
        folio.add(UiKit.space(10));

        // 3. Recommended Practice Problems (Checkable + External Link + Built-in AQU Bench Launcher)
        addSectionTitle(folio, "PRACTICE PROBLEMS  ·  SUGGESTED TARGET: " + topic.suggestedProblemCount());
        for (CpPracticeProblem prob : topic.problems()) {
            boolean done = solved.contains(prob.id());
            folio.add(problemRow(topic.id(), prob, done));
            folio.add(UiKit.space(8));
        }
        folio.add(UiKit.space(10));

        // 4. Outcomes
        addSectionTitle(folio, "AFTER COMPLETING THIS TOPIC YOU CAN");
        for (String outcome : topic.learningOutcomes()) {
            folio.add(bulletLine("✓", outcome, Theme.SUCCESS));
        }
        folio.add(UiKit.space(14));

        // 5. Common Mistakes
        addSectionTitle(folio, "COMMON MISTAKES TO AVOID");
        for (String mistake : topic.commonMistakes()) {
            folio.add(bulletLine("!", mistake, Theme.ERROR));
        }
        folio.add(UiKit.space(14));

        // 6. Optional Advanced Material
        if (!topic.optionalAdvancedMaterial().isEmpty()) {
            addSectionTitle(folio, "OPTIONAL ADVANCED EXTENSION");
            folio.add(bulletLine("→", topic.optionalAdvancedMaterial(), Theme.MUTED));
        }

        JScrollPane folioScroll = UiKit.scroll(folio);
        folioScroll.getViewport().setBackground(Theme.PANEL);
        root.add(folioScroll, BorderLayout.CENTER);

        detailHost.add(root, BorderLayout.CENTER);
        detailHost.revalidate();
        detailHost.repaint();
    }

    private JButton branchChip(CpTopic target, String text, boolean isPrereq) {
        CpTopicProgress tp = progressMap.getOrDefault(target.id(), CpTopicProgress.empty());
        Color fg = tp.status().isDone() ? Theme.SUCCESS : (isPrereq ? Theme.CYAN : Theme.INK);
        JButton b = new JButton(text);
        b.setFont(Theme.mono(10, Font.BOLD));
        b.setForeground(fg);
        b.setBackground(Theme.BG);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_STRONG),
                new EmptyBorder(3, 7, 3, 7)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            showRecommendationBanner = false;
            selectTopic(target.id(), true);
        });
        return b;
    }

    private void addSectionTitle(JPanel parent, String text) {
        JLabel hdr = UiKit.mono(text, 10, true, Theme.SUBTLE);
        hdr.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(0, 0, 5, 0)));
        hdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        parent.add(hdr);
        parent.add(UiKit.space(8));
    }

    private JPanel bulletLine(String glyph, String body, Color glyphColor) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(2, 0, 4, 0));
        JLabel mark = UiKit.mono(glyph, 12, true, glyphColor);
        mark.setVerticalAlignment(SwingConstants.TOP);
        mark.setPreferredSize(new Dimension(14, 18));
        row.add(mark, BorderLayout.WEST);

        JTextArea text = new JTextArea(body);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setBorder(null);
        text.setFont(Theme.font(13, Font.PLAIN));
        text.setForeground(Theme.INK);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    private JPanel resourceRow(String topicId, CpResource res, boolean checked) {
        JPanel row = new JPanel(new BorderLayout(10, 4));
        row.setBackground(Theme.BG);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(checked ? Theme.SUCCESS : Theme.BORDER),
                new EmptyBorder(9, 10, 9, 10)));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox cb = new JCheckBox("", checked);
        cb.setOpaque(false);
        cb.setFocusPainted(false);
        cb.setVerticalAlignment(SwingConstants.TOP);
        cb.addActionListener(e -> {
            cpService.toggleResource(topicId, res.id());
            refreshData();
            rebuildLevelBar();
            canvas.repaint();
            renderDetail();
        });
        row.add(cb, BorderLayout.WEST);

        JPanel center = UiKit.vertical(3);
        center.add(UiKit.mono(res.source().toUpperCase(Locale.ROOT) + "  ·  " + res.type().displayName().toUpperCase(Locale.ROOT)
                + "  ·  " + res.difficulty().toUpperCase(Locale.ROOT), 9, true, Theme.CYAN));
        center.add(UiKit.text(res.title(), 13, true, Theme.INK));
        if (!res.summary().isEmpty()) {
            JTextArea sum = new JTextArea(res.summary());
            sum.setEditable(false);
            sum.setLineWrap(true);
            sum.setWrapStyleWord(true);
            sum.setOpaque(false);
            sum.setBorder(null);
            sum.setFont(Theme.font(12, Font.PLAIN));
            sum.setForeground(Theme.MUTED);
            center.add(sum);
        }
        row.add(center, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        right.setOpaque(false);
        UiKit.Button open = new UiKit.Button("Open  →", UiKit.Button.Style.SECONDARY);
        open.setFont(Theme.font(11, Font.BOLD));
        open.setBorder(new EmptyBorder(5, 10, 5, 10));
        open.setToolTipText(res.url());
        open.addActionListener(e -> openExternalUrl(res.url()));
        right.add(open);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private JPanel problemRow(String topicId, CpPracticeProblem prob, boolean checked) {
        JPanel row = new JPanel(new BorderLayout(10, 4));
        row.setBackground(Theme.BG);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(checked ? Theme.SUCCESS : Theme.BORDER),
                new EmptyBorder(8, 10, 8, 10)));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox cb = new JCheckBox("", checked);
        cb.setOpaque(false);
        cb.setFocusPainted(false);
        cb.addActionListener(e -> {
            cpService.toggleProblem(topicId, prob.id());
            refreshData();
            rebuildLevelBar();
            canvas.repaint();
            renderDetail();
        });
        row.add(cb, BorderLayout.WEST);

        JPanel center = UiKit.vertical(2);
        center.add(UiKit.mono(prob.platform().toUpperCase(Locale.ROOT) + "  ·  " + prob.difficulty().toUpperCase(Locale.ROOT),
                9, true, Theme.ACCENT));
        center.add(UiKit.text(prob.title(), 13, true, Theme.INK));
        row.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        if (prob.hasInternalProblem()) {
            UiKit.Button solveLocal = new UiKit.Button("Solve in AQU", UiKit.Button.Style.PRIMARY);
            solveLocal.setFont(Theme.font(11, Font.BOLD));
            solveLocal.setBorder(new EmptyBorder(5, 10, 5, 10));
            solveLocal.addActionListener(e -> openInternalProblem.accept(prob.internalProblemId()));
            actions.add(solveLocal);
        }
        // A linked local AQU exercise and its external practice URL are often different problems.
        // Do not imply the browser link opens the identical problem statement.
        UiKit.Button openExt = new UiKit.Button(
                prob.hasInternalProblem() ? "Related practice  →" : "Open problem  →",
                UiKit.Button.Style.SECONDARY);
        openExt.setFont(Theme.font(11, Font.BOLD));
        openExt.setBorder(new EmptyBorder(5, 9, 5, 9));
        openExt.setToolTipText(prob.hasInternalProblem()
                ? "Different external practice problem on a related topic: " + prob.url()
                : prob.url());
        openExt.addActionListener(e -> openExternalUrl(prob.url()));
        actions.add(openExt);
        row.add(actions, BorderLayout.EAST);
        return row;
    }

    private void openExternalUrl(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
                return;
            }
        } catch (Exception ignored) { }
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(url), null);
            JOptionPane.showMessageDialog(frame, "URL copied to clipboard:\n" + url, "Open Resource", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Open this URL in your browser:\n" + url, "Open Resource", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
