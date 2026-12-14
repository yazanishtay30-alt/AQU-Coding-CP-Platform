package com.aqu.coding.auth.ui;

import com.aqu.coding.auth.media.ImageTools;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;

/** Editorial UI primitives built on hairline rules, crisp ink contrast, and restrained motion. */
public final class UiKit {
    private UiKit() { }

    public static JLabel text(String string, int size, boolean bold, Color color) {
        JLabel l = new JLabel(string);
        l.setForeground(color);
        l.setFont(Theme.font(size, bold ? Font.BOLD : Font.PLAIN));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel serif(String string, int size, boolean bold, Color color) {
        JLabel l = new JLabel(string);
        l.setForeground(color);
        l.setFont(Theme.serif(size, bold ? Font.BOLD : Font.PLAIN));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel mono(String string, int size, boolean bold, Color color) {
        JLabel l = new JLabel(string);
        l.setForeground(color);
        l.setFont(Theme.mono(size, bold ? Font.BOLD : Font.PLAIN));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel html(String value, int size, Color color) {
        JLabel l = text("<html>" + value + "</html>", size, false, color);
        return l;
    }

    public static JPanel vertical(int gap) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    public static JPanel horizontal(int gap) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    public static Component space(int h) { return Box.createRigidArea(new Dimension(0, h)); }

    public static JPanel flexibleRow(Component left, Component right) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    /** Crisp architectural surface with hairline 1px rule instead of heavy rounded cards. */
    public static class Surface extends JPanel {
        private final int radius;
        private final Color color;
        private final Color line;
        private final Color topAccent;

        public Surface(int radius, Color color, Color line) {
            this(radius, color, line, null);
        }

        public Surface(int radius, Color color, Color line, Color topAccent) {
            this.radius = radius;
            this.color = color;
            this.line = line;
            this.topAccent = topAccent;
            setOpaque(false);
        }

        public Surface() { this(4, Theme.PANEL, Theme.BORDER, null); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            a.setColor(color);
            if (radius <= 2) {
                a.fillRect(0, 0, w, h);
                if (line != null) {
                    a.setColor(line);
                    a.drawRect(0, 0, w - 1, h - 1);
                }
            } else {
                a.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
                if (line != null) {
                    a.setColor(line);
                    a.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
                }
            }
            if (topAccent != null) {
                a.setColor(topAccent);
                a.fillRect(1, 1, w - 2, 3);
            }
            a.dispose();
            super.paintComponent(g);
        }
    }

    /** Warm limestone canvas with subtle top tonal warmth and zero decorative gradients. */
    public static class GradientBackground extends JPanel {
        public GradientBackground() { setOpaque(true); setBackground(Theme.BG); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D a = (Graphics2D) g.create();
            int w = getWidth(), h = getHeight();
            a.setColor(Theme.BG);
            a.fillRect(0, 0, w, h);
            // Subtle architectural paper grain line at very top
            a.setColor(Theme.ACCENT);
            a.fillRect(0, 0, w, 2);
            a.dispose();
        }
    }

    /** Tactile flat-ink button: sharp corners, crisp rule borders, zero gradients. */
    public static class Button extends JButton {
        public enum Style { PRIMARY, ACCENT, SECONDARY, SUBTLE, DANGER }
        private final Style style;
        private boolean hovered, pressed;

        public Button(String title, Style style) {
            super(title);
            this.style = style;
            setFont(Theme.font(14, Font.BOLD));
            setForeground(foregroundFor(style));
            setBorder(style == Style.SUBTLE ? new EmptyBorder(6, 2, 6, 2) : new EmptyBorder(11, 18, 11, 18));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMinimumSize(new Dimension(style == Style.SUBTLE ? 40 : 88, style == Style.SUBTLE ? 30 : 40));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        private static Color foregroundFor(Style s) {
            return switch (s) {
                case PRIMARY, ACCENT -> Theme.WHITE;
                case DANGER -> Theme.ERROR;
                case SECONDARY, SUBTLE -> Theme.INK;
            };
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!isEnabled()) a.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            int w = getWidth(), h = getHeight();

            if (style == Style.PRIMARY) {
                Color bg = pressed ? new Color(138, 56, 20) : hovered ? Theme.ACCENT : Theme.INK;
                a.setColor(bg);
                a.fillRoundRect(0, 0, w - 1, h - 1, 4, 4);
                // Small warm brass corner tick on idle state
                if (!hovered && !pressed) {
                    a.setColor(Theme.ACCENT);
                    a.fillRect(0, 0, 4, h - 1);
                }
            } else if (style == Style.ACCENT) {
                Color bg = pressed ? new Color(130, 52, 18) : hovered ? Theme.ACCENT_HOVER : Theme.ACCENT;
                a.setColor(bg);
                a.fillRoundRect(0, 0, w - 1, h - 1, 4, 4);
            } else if (style == Style.SECONDARY) {
                Color bg = pressed ? Theme.BG_ALT : hovered ? new Color(239, 234, 223) : Theme.PANEL;
                a.setColor(bg);
                a.fillRoundRect(0, 0, w - 1, h - 1, 4, 4);
                a.setColor(hovered ? Theme.INK : Theme.BORDER_STRONG);
                a.drawRoundRect(0, 0, w - 1, h - 1, 4, 4);
            } else if (style == Style.DANGER) {
                if (hovered || pressed) {
                    a.setColor(new Color(178, 53, 66, pressed ? 34 : 20));
                    a.fillRoundRect(0, 0, w - 1, h - 1, 4, 4);
                }
                a.setColor(new Color(178, 53, 66, hovered ? 210 : 130));
                a.drawRoundRect(0, 0, w - 1, h - 1, 4, 4);
            } else {
                // SUBTLE: editorial text link with underline on hover
                if (hovered) {
                    a.setColor(Theme.ACCENT);
                    int y = h - 4;
                    a.fillRect(2, y, Math.max(0, w - 4), 1);
                }
            }

            if (isFocusOwner()) {
                a.setColor(Theme.CYAN);
                a.setStroke(new BasicStroke(1.5f));
                a.drawRoundRect(2, 2, w - 5, h - 5, 3, 3);
            }
            a.dispose();
            super.paintComponent(g);
        }
    }

    /** Flat typographic navigation tab with bottom rule indicator for the workspace masthead. */
    public static class NavTab extends JButton {
        private boolean active;
        private boolean hovered;

        public NavTab(String title) {
            super(title);
            setFont(Theme.font(13, Font.BOLD));
            setForeground(Theme.MUTED);
            setBorder(new EmptyBorder(10, 11, 10, 11));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Theme.INK : Theme.MUTED);
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            int w = getWidth(), h = getHeight();
            if (hovered && !active) {
                a.setColor(new Color(24, 25, 29, 10));
                a.fillRect(0, 2, w, h - 4);
            }
            if (active) {
                a.setColor(Theme.ACCENT);
                a.fillRect(6, h - 3, Math.max(0, w - 12), 2);
            } else if (hovered) {
                a.setColor(Theme.BORDER_STRONG);
                a.fillRect(6, h - 2, Math.max(0, w - 12), 1);
            }
            a.dispose();
            super.paintComponent(g);
        }
    }

    /** Ruled input field. Preserves direct child JLabel with exact `label` text for UI tests. */
    public static class Field extends JPanel {
        private final JComponent field;
        private boolean focused;

        public Field(String label, String hint, boolean password) {
            setOpaque(false);
            setLayout(new BorderLayout(0, 6));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel title = new JLabel(label);
            title.setForeground(Theme.MUTED);
            title.setFont(Theme.mono(11, Font.BOLD));
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(title, BorderLayout.NORTH);

            field = password ? new HintPasswordField(hint) : new HintTextField(hint);
            field.setForeground(Theme.INK);
            field.setFont(Theme.font(14, Font.PLAIN));
            field.setBorder(new EmptyBorder(0, 12, 0, 12));
            field.setOpaque(false);
            field.setPreferredSize(new Dimension(250, 42));

            JPanel box = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D a = (Graphics2D) g.create();
                    int w = getWidth(), h = getHeight();
                    a.setColor(Theme.INPUT);
                    a.fillRect(0, 0, w, h);
                    a.setColor(focused ? Theme.INK : Theme.BORDER);
                    a.drawRect(0, 0, w - 1, h - 1);
                    if (focused) {
                        a.setColor(Theme.ACCENT);
                        a.fillRect(0, h - 2, w, 2);
                    }
                    a.dispose();
                    super.paintComponent(g);
                }
            };
            box.setOpaque(false);
            box.add(field, BorderLayout.CENTER);
            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; box.repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; box.repaint(); }
            });
            add(box, BorderLayout.CENTER);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        }

        public String getText() { return ((JTextField) field).getText(); }
        public char[] getPassword() { return field instanceof JPasswordField p ? p.getPassword() : getText().toCharArray(); }
        public void clear() { ((JTextField) field).setText(""); }
        public JTextField input() { return (JTextField) field; }
        public void focus() { field.requestFocusInWindow(); }
        public void onEnter(Runnable action) { ((JTextField) field).addActionListener(e -> action.run()); }
    }

    public static class HintTextField extends JTextField {
        private final String hint;
        HintTextField(String hint) {
            this.hint = hint;
            setCaretColor(Theme.ACCENT);
            setSelectionColor(new Color(184, 82, 36, 48));
            setSelectedTextColor(Theme.INK);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) drawHint(g, hint, getHeight());
        }
    }

    public static class HintPasswordField extends JPasswordField {
        private final String hint;
        HintPasswordField(String hint) {
            this.hint = hint;
            setCaretColor(Theme.ACCENT);
            setSelectionColor(new Color(184, 82, 36, 48));
            setSelectedTextColor(Theme.INK);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getDocument().getLength() == 0 && !isFocusOwner()) drawHint(g, hint, getHeight());
        }
    }

    private static void drawHint(Graphics g, String hint, int h) {
        if (hint == null || hint.isEmpty()) return;
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        gg.setFont(Theme.font(13, Font.PLAIN));
        gg.setColor(Theme.SUBTLE);
        FontMetrics fm = gg.getFontMetrics();
        gg.drawString(hint, 12, (h - fm.getHeight()) / 2 + fm.getAscent());
        gg.dispose();
    }

    public static class Avatar extends JComponent {
        private BufferedImage image;
        private String initials;
        private final int size;

        public Avatar(int size, byte[] picture, String name) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setData(picture, name);
        }

        public void setData(byte[] picture, String name) {
            this.image = ImageTools.decode(picture);
            this.initials = initials(name);
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            a.setColor(Theme.DARK_SURFACE);
            a.fillOval(1, 1, size - 2, size - 2);
            if (image != null) {
                a.setClip(new Ellipse2D.Double(3, 3, size - 6, size - 6));
                double factor = Math.max((double) size / image.getWidth(), (double) size / image.getHeight());
                int w = (int) Math.ceil(image.getWidth() * factor), h = (int) Math.ceil(image.getHeight() * factor);
                a.drawImage(image, (size - w) / 2, (size - h) / 2, w, h, null);
                a.setClip(null);
            } else {
                a.setColor(Theme.WHITE);
                a.setFont(Theme.serif(Math.max(13, size / 3), Font.BOLD));
                FontMetrics m = a.getFontMetrics();
                a.drawString(initials, (size - m.stringWidth(initials)) / 2, (size - m.getHeight()) / 2 + m.getAscent());
            }
            a.setColor(Theme.ACCENT_2);
            a.setStroke(new BasicStroke(1.5f));
            a.drawOval(1, 1, size - 3, size - 3);
            a.dispose();
        }

        private String initials(String name) {
            if (name == null || name.isBlank()) return "A";
            String[] parts = name.trim().split("\\s+");
            if (parts.length > 1) return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
            return name.substring(0, 1).toUpperCase();
        }
    }

    public static JSeparator separator() {
        JSeparator s = new JSeparator();
        s.setForeground(Theme.BORDER);
        s.setBackground(Theme.BORDER);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public static JScrollPane scroll(Component content) {
        JScrollPane s = new JScrollPane(content, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(null);
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        styleScrollBar(s.getVerticalScrollBar(), Theme.BG, Theme.BORDER_STRONG);
        return s;
    }

    public static void styleScrollBar(JScrollBar bar, Color track, Color thumb) {
        bar.setUnitIncrement(18);
        bar.setPreferredSize(new Dimension(8, 8));
        bar.setOpaque(false);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = thumb;
                trackColor = track;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return zero(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zero(); }
            private JButton zero() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(track);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !bar.isEnabled()) return;
                Graphics2D a = (Graphics2D) g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(isDragging || isThumbRollover() ? Theme.ACCENT : thumb);
                a.fillRoundRect(r.x + 1, r.y + 2, Math.max(2, r.width - 2), Math.max(8, r.height - 4), 4, 4);
                a.dispose();
            }
        });
    }

    public static <T> void styleCombo(JComboBox<T> combo, boolean dark) {
        combo.setFont(Theme.font(13, Font.BOLD));
        combo.setFocusable(false);
        Color bg = dark ? Theme.DARK_ALT : Theme.INPUT;
        Color fg = dark ? Theme.DARK_TEXT : Theme.INK;
        Color border = dark ? Theme.DARK_BORDER : Theme.BORDER_STRONG;
        combo.setBackground(bg);
        combo.setForeground(fg);
        combo.setBorder(BorderFactory.createLineBorder(border, 1));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(Theme.font(13, index < 0 ? Font.BOLD : Font.PLAIN));
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    l.setBackground(Theme.ACCENT);
                    l.setForeground(Theme.WHITE);
                } else {
                    l.setBackground(bg);
                    l.setForeground(fg);
                }
                return l;
            }
        });
        combo.setUI(new BasicComboBoxUI() {
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(bg);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
            @Override public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                ListCellRenderer<? super Object> renderer = comboBox.getRenderer();
                Component c = renderer.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
                c.setFont(comboBox.getFont());
                c.setForeground(fg);
                c.setBackground(bg);
                if (c instanceof JComponent jc) jc.setOpaque(true);
                currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, c instanceof JPanel);
            }
            @Override protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D a = (Graphics2D) g.create();
                        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        a.setColor(bg);
                        a.fillRect(0, 0, getWidth(), getHeight());
                        a.setColor(dark ? Theme.DARK_MUTED : Theme.MUTED);
                        a.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        a.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        a.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        a.dispose();
                    }
                };
                b.setBorder(new EmptyBorder(0, 8, 0, 8));
                b.setContentAreaFilled(false);
                b.setFocusPainted(false);
                return b;
            }
        });
    }

    /** Flat editorial table header replacing native OS 3D bevels. */
    public static void styleTableHeader(JTable table) {
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                l.setBackground(Theme.BG_ALT);
                l.setForeground(Theme.MUTED);
                l.setFont(Theme.mono(11, Font.BOLD));
                l.setText(value == null ? "" : value.toString().toUpperCase(java.util.Locale.ROOT));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_STRONG),
                        new EmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });
    }

    public static void styleSplit(JSplitPane split, boolean dark) {
        split.setBorder(null);
        split.setOpaque(false);
        split.setUI(new BasicSplitPaneUI() {
            @Override public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override public void paint(Graphics g) {
                        Graphics2D a = (Graphics2D) g.create();
                        a.setColor(dark ? Theme.DARK_SURFACE : Theme.BG);
                        a.fillRect(0, 0, getWidth(), getHeight());
                        a.setColor(dark ? Theme.DARK_BORDER : Theme.BORDER);
                        if (split.getOrientation() == JSplitPane.HORIZONTAL_SPLIT) {
                            int mx = getWidth() / 2;
                            a.drawLine(mx, 0, mx, getHeight());
                            a.setColor(Theme.ACCENT);
                            int cy = getHeight() / 2;
                            for (int dy = -12; dy <= 12; dy += 6) a.fillOval(mx - 1, cy + dy, 3, 3);
                        } else {
                            int my = getHeight() / 2;
                            a.drawLine(0, my, getWidth(), my);
                            a.setColor(Theme.ACCENT);
                            int cx = getWidth() / 2;
                            for (int dx = -12; dx <= 12; dx += 6) a.fillOval(cx + dx, my - 1, 3, 3);
                        }
                        a.dispose();
                    }
                };
            }
        });
    }

    public static JPanel centered(Component child, int verticalPadding) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(verticalPadding, 32, verticalPadding, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.CENTER;
        c.weightx = 1; c.weighty = 1; c.fill = GridBagConstraints.NONE;
        wrapper.add(child, c);
        return wrapper;
    }

    /** Typographic rule tag (replaces glowing purple pills). */
    public static JPanel rolePill(String caption, Color foreground) {
        JPanel tag = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D) g.create();
                a.setColor(Theme.BG_ALT);
                a.fillRect(0, 0, getWidth(), getHeight());
                a.setColor(foreground);
                a.fillRect(0, 0, 3, getHeight());
                a.setColor(Theme.BORDER);
                a.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                a.dispose();
                super.paintComponent(g);
            }
        };
        tag.setOpaque(false);
        tag.setBorder(new EmptyBorder(6, 12, 6, 12));
        tag.add(mono(caption.toUpperCase(java.util.Locale.ROOT), 11, true, foreground), BorderLayout.CENTER);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tag;
    }
}
