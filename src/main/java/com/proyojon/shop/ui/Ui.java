package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.Locale;

/** Small painting/formatting helpers. */
public final class Ui {
    private Ui() {}

    public static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a))); }

    public static Color lerp(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t), (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    public static void shadow(Graphics2D g, int x, int y, int w, int h, int arc, int spread, int maxAlpha) {
        for (int i = spread; i > 0; i--) {
            int a = (int) (maxAlpha * Math.pow(1 - i / (double) (spread + 1), 2) / 4);
            g.setColor(new Color(0, 0, 0, Math.max(1, a)));
            g.fill(new RoundRectangle2D.Double(x - i, y - i + spread / 3.0, w + 2 * i, h + 2 * i, arc + i, arc + i));
        }
    }

    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(Locale.US);
    public static String money(double v) { return MONEY.format(v); }

    public static String orderNo(int id) { return "#" + (1000 + id); }

    private static final java.time.format.DateTimeFormatter DT = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy  HH:mm", Locale.ENGLISH);
    public static String date(java.time.LocalDateTime t) { return t == null ? "" : DT.format(t); }

    public static String compact(double v) {
        if (v >= 1000) return String.format("$%.1fk", v / 1000);
        return "$" + (int) v;
    }

    public static String initials(String name) {
        String[] p = name.trim().split("\\s+");
        String s = p[0].substring(0, 1) + (p.length > 1 ? p[p.length - 1].substring(0, 1) : "");
        return s.toUpperCase();
    }

    /** Attaches the listener to the component and all current descendants. */
    public static void deepMouse(Component c, MouseAdapter l) {
        c.addMouseListener(l);
        if (c instanceof Container k) for (Component ch : k.getComponents()) deepMouse(ch, l);
    }

    /** Hover callback that stays "inside" while the pointer moves between child components. */
    public static void hover(JComponent root, java.util.function.Consumer<Boolean> cb) {
        deepMouse(root, new MouseAdapter() {
            boolean in;
            void check() {
                Point p = MouseInfo.getPointerInfo().getLocation();
                SwingUtilities.convertPointFromScreen(p, root);
                boolean now = root.contains(p);
                if (now != in) { in = now; cb.accept(now); }
            }
            @Override public void mouseEntered(MouseEvent e) { check(); }
            @Override public void mouseExited(MouseEvent e) { SwingUtilities.invokeLater(this::check); }
        });
    }

    public static JLabel label(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f); l.setForeground(c);
        return l;
    }

    public static JPanel transparent(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }
}
