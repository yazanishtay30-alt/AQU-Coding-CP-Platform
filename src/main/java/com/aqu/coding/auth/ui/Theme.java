package com.aqu.coding.auth.ui;

import java.awt.*;

/**
 * Al-Quds Limestone & Ink design tokens:
 * warm sunlit stone surfaces, charcoal ink typography, terracotta & ochre accents,
 * and a matte obsidian surface reserved for the brand folio and code editor bench.
 */
public final class Theme {
    private Theme() { }

    // Warm limestone paper & sheet surfaces
    public static final Color BG = new Color(244, 240, 232);          // #F4F0E8
    public static final Color BG_ALT = new Color(235, 229, 216);      // #EBE5D8
    public static final Color PANEL = new Color(250, 248, 243);       // #FAF8F3
    public static final Color INPUT = new Color(255, 254, 251);       // #FFFEFB
    public static final Color BORDER = new Color(211, 204, 189);      // #D3CCBD
    public static final Color BORDER_STRONG = new Color(166, 159, 144); // #A69F90

    // Typography ink & dark surfaces
    public static final Color INK = new Color(24, 25, 29);            // #18191D
    public static final Color WHITE = new Color(250, 248, 243);       // #FAF8F3 (on dark surfaces)
    public static final Color MUTED = new Color(91, 88, 81);          // #5B5851
    public static final Color SUBTLE = new Color(136, 130, 119);      // #888277
    public static final Color DARK_SURFACE = new Color(21, 23, 28);   // #15171C
    public static final Color DARK_ALT = new Color(29, 32, 39);       // #1D2027
    public static final Color DARK_BORDER = new Color(46, 50, 61);    // #2E323D
    public static final Color DARK_TEXT = new Color(238, 234, 224);   // #EEEAE0
    public static final Color DARK_MUTED = new Color(154, 158, 168);  // #9A9EA8

    // Purposeful architectural accents
    public static final Color ACCENT = new Color(184, 82, 36);        // #B85224 Terracotta
    public static final Color ACCENT_HOVER = new Color(158, 66, 24);  // #9E4218
    public static final Color ACCENT_2 = new Color(194, 137, 43);     // #C2892B Dome Ochre
    public static final Color CYAN = new Color(35, 78, 122);          // #234E7A Blueprint Cobalt
    public static final Color SUCCESS = new Color(42, 107, 78);       // #2A6B4E Olive
    public static final Color ERROR = new Color(178, 53, 66);         // #B23542 Crimson
    public static final Color AMBER = new Color(184, 118, 26);        // #B8761A Warm Ochre

    private static final String SANS_FAMILY = pickFamily("Inter", "Segoe UI", "SF Pro Text", Font.SANS_SERIF);
    private static final String SERIF_FAMILY = pickFamily("Georgia", "Cambria", "Times New Roman", Font.SERIF);
    private static final String MONO_FAMILY = pickFamily("JetBrains Mono", "Cascadia Code", "Consolas", Font.MONOSPACED);

    public static Font font(int size, int style) {
        return new Font(SANS_FAMILY, style, size);
    }

    public static Font serif(int size, int style) {
        return new Font(SERIF_FAMILY, style, size);
    }

    public static Font mono(int size, int style) {
        return new Font(MONO_FAMILY, style, size);
    }

    private static String pickFamily(String... candidates) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String candidate : candidates) {
            for (String installed : available) {
                if (installed.equalsIgnoreCase(candidate)) {
                    return installed;
                }
            }
        }
        return candidates[candidates.length - 1];
    }
}
