package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Rounded button with animated hover/press. */
public class Btn extends JButton {
    public enum Kind { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Kind kind;
    private double hover, press;
    private Timer anim;
    private String iconName;
    private int iconSize = 16;

    public Btn(String text, Kind kind) { this(text, null, kind); }

    public Btn(String text, String icon, Kind kind) {
        super(text);
        this.kind = kind;
        this.iconName = icon;
        setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(Font.BOLD, 13f));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setIconTextGap(8);
        setRolloverEnabled(false);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { tween(1, hover, true); }
            @Override public void mouseExited(MouseEvent e) { tween(0, hover, true); }
            @Override public void mousePressed(MouseEvent e) { press = 1; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { press = 0; repaint(); }
        });
        refreshColors();
    }

    public static Btn icon(String icon, String tooltip) {
        Btn b = new Btn(null, icon, Kind.GHOST);
        b.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 10));
        b.setToolTipText(tooltip);
        return b;
    }

    public Btn withIconSize(int s) { iconSize = s; refreshColors(); return this; }

    private void tween(double target, double from, boolean h) {
        if (anim != null) anim.stop();
        anim = Anim.run(160, t -> { hover = from + (target - from) * t; repaint(); });
    }

    private Color fg() {
        return switch (kind) {
            case PRIMARY, DANGER -> Color.WHITE;
            case SECONDARY -> Theme.text;
            case GHOST -> Ui.lerp(Theme.muted, Theme.text, hover);
        };
    }

    private void refreshColors() {
        setForeground(fg());
        if (iconName != null) setIcon(Icons.of(iconName, iconSize, fg()));
    }

    @Override public void updateUI() { super.updateUI(); if (kind != null) refreshColors(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int w = getWidth(), h = getHeight();
        Color base = switch (kind) {
            case PRIMARY -> Ui.lerp(Theme.ACCENT, Theme.ACCENT_DARK, hover);
            case DANGER -> Ui.lerp(Theme.DANGER, Theme.DANGER.darker(), hover);
            case SECONDARY -> Ui.lerp(Theme.surface2, Ui.lerp(Theme.surface2, Theme.border, .9), hover);
            case GHOST -> Ui.alpha(Theme.muted, (int) (hover * 40));
        };
        if (!isEnabled()) base = Ui.alpha(base, 90);
        if (kind == Kind.PRIMARY && isEnabled()) {
            g2.setColor(Ui.alpha(Theme.ACCENT, (int) (45 * hover)));
            g2.fillRoundRect(2, 5, w - 4, h - 3, 14, 14);
        }
        g2.setColor(base);
        g2.fillRoundRect(0, 0, w, h - (int) (press * 0) , 12, 12);
        if (kind == Kind.SECONDARY) { g2.setColor(Theme.border); g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12); }
        g2.dispose();
        setForeground(fg());
        if (iconName != null) setIcon(Icons.of(iconName, iconSize, fg()));
        super.paintComponent(g);
    }
}
