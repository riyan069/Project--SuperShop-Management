package com.proyojon.shop.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/** Central design tokens + Look&Feel setup. Switch at runtime with {@link #apply(boolean)}. */
public final class Theme {
    private Theme() {}

    public static boolean dark = true;
    public static Color bg, surface, surface2, border, text, muted;
    public static final Color ACCENT = new Color(0x10B981);
    public static final Color ACCENT_DARK = new Color(0x059669);
    public static final Color INFO = new Color(0x3B82F6);
    public static final Color WARN = new Color(0xF59E0B);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color VIOLET = new Color(0x8B5CF6);
    public static final Color[] PALETTE = {ACCENT, INFO, WARN, VIOLET, new Color(0xEC4899), new Color(0x06B6D4), new Color(0xF97316)};

    private static boolean inited;
    private static void init() {
        if (inited) return;
        inited = true;
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("TabbedPane.showTabSeparators", false);
        UIManager.put("Table.rowHeight", 46);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("TableHeader.height", 40);
        UIManager.put("PopupMenu.borderCornerRadius", 12);
        UIManager.put("Popup.dropShadowPainted", true);
        UIManager.put("ComboBox.padding", new Insets(6, 10, 6, 10));
        UIManager.put("TextField.margin", new Insets(6, 10, 6, 10));
        UIManager.put("PasswordField.margin", new Insets(6, 10, 6, 10));
        UIManager.put("Spinner.padding", new Insets(6, 10, 6, 10));
    }

    public static void apply(boolean useDark) {
        dark = useDark;
        if (useDark) {
            bg = new Color(0x0B1220); surface = new Color(0x121A2B); surface2 = new Color(0x1A2438);
            border = new Color(0x263248); text = new Color(0xE6EDF7); muted = new Color(0x8A99B2);
        } else {
            bg = new Color(0xF3F6FA); surface = Color.WHITE; surface2 = new Color(0xF1F5F9);
            border = new Color(0xE2E8F0); text = new Color(0x0F172A); muted = new Color(0x64748B);
        }
        init();
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@accentColor", "#10B981",
                "@background", hex(surface),
                "@foreground", hex(text)));
        try {
            if (useDark) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } else {
                UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            }
        } catch (Exception e) { throw new IllegalStateException(e); }
        FlatLaf.updateUI();
    }

    public static String hex(Color c) { return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue()); }

    public static Font font(int style, float size) { return new Font(FlatInterFont.FAMILY, style, 1).deriveFont(style, size); }
    public static Font h1() { return font(Font.BOLD, 26f); }
    public static Font h2() { return font(Font.BOLD, 18f); }
    public static Font body() { return font(Font.PLAIN, 13.5f); }
    public static Font small() { return font(Font.PLAIN, 12f); }
}
