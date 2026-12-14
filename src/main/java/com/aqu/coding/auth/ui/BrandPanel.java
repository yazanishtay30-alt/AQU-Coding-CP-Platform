package com.aqu.coding.auth.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Matte obsidian architectural folio framing the AQU Coding seal. */
public final class BrandPanel extends JPanel {
    private BufferedImage logo;

    public BrandPanel() {
        setPreferredSize(new Dimension(430, 760));
        setMinimumSize(new Dimension(390, 500));
        setBackground(Theme.DARK_SURFACE);
        try {
            logo = ImageIO.read(BrandPanel.class.getResource("/branding.png"));
        } catch (IOException | IllegalArgumentException e) {
            logo = null;
        }
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D a = (Graphics2D) g.create();
        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        // Flat matte obsidian folio instead of purple gradient
        a.setColor(Theme.DARK_SURFACE);
        a.fillRect(0, 0, w, h);

        // Top terracotta architectural hairline
        a.setColor(Theme.ACCENT);
        a.fillRect(0, 0, w, 2);

        // Right structural rule separating dark folio from warm limestone canvas
        a.setColor(Theme.DARK_BORDER);
        a.drawLine(w - 1, 0, w - 1, h);

        // Top university masthead
        int pad = 38;
        a.setFont(Theme.mono(11, Font.BOLD));
        a.setColor(Theme.ACCENT_2);
        drawTracked(a, "AL-QUDS UNIVERSITY  ·  JERUSALEM", pad, 46, 1.4f);

        a.setColor(Theme.DARK_BORDER);
        a.drawLine(pad, 62, w - pad, 62);

        // Archival museum plate framing the provided emblem
        int imageSize = Math.min(w - pad * 2 - 20, Math.min(340, Math.max(220, h - 350)));
        int platePad = 10;
        int plateSize = imageSize + platePad * 2;
        int px = (w - plateSize) / 2;
        int py = Math.max(88, (h - plateSize) / 2 - 54);

        a.setColor(new Color(12, 13, 18));
        a.fillRect(px, py, plateSize, plateSize);
        a.setColor(new Color(194, 137, 43, 95));
        a.drawRect(px, py, plateSize, plateSize);

        if (logo != null) {
            a.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            a.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            a.drawImage(logo, px + platePad, py + platePad, imageSize, imageSize, null);
        }

        // Plate caption directly beneath
        a.setFont(Theme.mono(10, Font.PLAIN));
        a.setColor(Theme.DARK_MUTED);
        a.drawString("FIG. 01  —  AQU CODING BENCHMARK SEAL", px, py + plateSize + 20);

        // Editorial serif manifesto anchored at lower third
        int textY = Math.max(py + plateSize + 68, h - 148);
        a.setColor(Theme.DARK_BORDER);
        a.drawLine(pad, textY - 28, w - pad, textY - 28);

        a.setFont(Theme.serif(25, Font.BOLD));
        a.setColor(Theme.WHITE);
        a.drawString("Build. Learn. Belong.", pad, textY);

        a.setFont(Theme.font(13, Font.PLAIN));
        a.setColor(Theme.DARK_MUTED);
        a.drawString("An offline-first coding bench for the AQU community.", pad, textY + 26);

        a.setFont(Theme.mono(10, Font.BOLD));
        a.setColor(new Color(184, 82, 36));
        drawTracked(a, "JAVA 21  ·  C++17  ·  PYTHON 3  ·  36 CHALLENGES", pad, h - 32, 0.8f);

        a.dispose();
    }

    private void drawTracked(Graphics2D a, String s, int x, int y, float spacing) {
        for (char c : s.toCharArray()) {
            a.drawString(String.valueOf(c), x, y);
            x += a.getFontMetrics().charWidth(c) + spacing;
        }
    }
}
