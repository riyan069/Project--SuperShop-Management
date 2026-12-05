package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Crisp vector icons drawn on a 24x24 grid (no image assets, no emoji-font surprises). */
public final class Icons {
    private Icons() {}

    public static Icon of(String name, int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = Ui.aa(g);
                g2.translate(x, y);
                g2.scale(size / 24.0, size / 24.0);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                draw(g2, name);
                g2.dispose();
            }
        };
    }

    private static Path2D p(double... c) { // M x y L x y ... ; NaN starts a new subpath
        Path2D.Double path = new Path2D.Double();
        boolean start = true;
        for (int i = 0; i < c.length; i += 2) {
            if (Double.isNaN(c[i])) { start = true; i--; continue; }
            if (start) { path.moveTo(c[i], c[i + 1]); start = false; } else path.lineTo(c[i], c[i + 1]);
        }
        return path;
    }
    private static final double N = Double.NaN;

    private static void draw(Graphics2D g, String n) {
        switch (n) {
            case "dashboard" -> { for (int[] r : new int[][]{{3, 3}, {14, 3}, {3, 14}, {14, 14}}) g.draw(new RoundRectangle2D.Double(r[0], r[1], 7, 7, 2, 2)); }
            case "box" -> { g.draw(p(12, 3, 21, 7.5, 21, 16.5, 12, 21, 3, 16.5, 3, 7.5, 12, 3)); g.draw(p(3, 7.5, 12, 12, 21, 7.5, N, N, 12, 12, 12, 21)); }
            case "receipt" -> { g.draw(p(6, 3, 18, 3, 18, 21, 15, 19, 12, 21, 9, 19, 6, 21, 6, 3)); g.draw(p(9, 8, 15, 8, N, N, 9, 12, 15, 12)); }
            case "users" -> { g.draw(new Ellipse2D.Double(5.5, 4.5, 7, 7)); g.draw(new Ellipse2D.Double(14.5, 6.5, 5, 5));
                Path2D a = new Path2D.Double(); a.moveTo(3, 20); a.curveTo(3, 15.5, 6, 14.5, 9, 14.5); a.curveTo(12, 14.5, 15, 15.5, 15, 20); g.draw(a);
                Path2D b = new Path2D.Double(); b.moveTo(17, 14.5); b.curveTo(19.5, 14.5, 21, 16, 21, 19); g.draw(b); }
            case "user" -> { g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                Path2D a = new Path2D.Double(); a.moveTo(4.5, 21); a.curveTo(4.5, 16, 8, 14.5, 12, 14.5); a.curveTo(16, 14.5, 19.5, 16, 19.5, 21); g.draw(a); }
            case "cart" -> { g.draw(p(2.5, 3.5, 5.5, 3.5, 8, 15.5, 18.5, 15.5, 20.5, 7, 6, 7)); g.fill(new Ellipse2D.Double(7.5, 18, 3, 3)); g.fill(new Ellipse2D.Double(15.5, 18, 3, 3)); }
            case "logout" -> { g.draw(p(10, 4, 5, 4, 5, 20, 10, 20)); g.draw(p(16, 8, 20, 12, 16, 16, N, N, 20, 12, 9, 12)); }
            case "sun" -> { g.draw(new Ellipse2D.Double(7.5, 7.5, 9, 9));
                for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; g.draw(new Line2D.Double(12 + Math.cos(a) * 6.5, 12 + Math.sin(a) * 6.5, 12 + Math.cos(a) * 9, 12 + Math.sin(a) * 9)); } }
            case "moon" -> { Area m = new Area(new Ellipse2D.Double(3.5, 3.5, 17, 17)); m.subtract(new Area(new Ellipse2D.Double(9, 1.5, 14, 14))); g.fill(m); }
            case "search" -> { g.draw(new Ellipse2D.Double(4, 4, 12.5, 12.5)); g.draw(p(14.5, 14.5, 20, 20)); }
            case "plus" -> g.draw(p(12, 5, 12, 19, N, N, 5, 12, 19, 12));
            case "minus" -> g.draw(p(5, 12, 19, 12));
            case "x" -> g.draw(p(6, 6, 18, 18, N, N, 18, 6, 6, 18));
            case "trash" -> { g.draw(p(4, 7, 20, 7, N, N, 9, 7, 9, 4, 15, 4, 15, 7, N, N, 6, 7, 7, 21, 17, 21, 18, 7, N, N, 10, 11, 10, 17, N, N, 14, 11, 14, 17)); }
            case "edit" -> g.draw(p(4, 20, 4, 16, 16, 4, 20, 8, 8, 20, 4, 20, N, N, 13, 7, 17, 11));
            case "download" -> g.draw(p(12, 4, 12, 15, N, N, 7, 10.5, 12, 15, 17, 10.5, N, N, 4, 20, 20, 20));
            case "lock" -> { g.draw(new RoundRectangle2D.Double(5, 11, 14, 10, 3, 3));
                Path2D a = new Path2D.Double(); a.moveTo(8, 11); a.lineTo(8, 8); a.curveTo(8, 3.5, 16, 3.5, 16, 8); a.lineTo(16, 11); g.draw(a); }
            case "shop" -> g.draw(p(3, 9, 5, 4, 19, 4, 21, 9, 3, 9, N, N, 4.5, 9, 4.5, 20, 19.5, 20, 19.5, 9, N, N, 10, 20, 10, 14, 14, 14, 14, 20));
            case "trend" -> g.draw(p(3, 17, 9, 11, 13, 15, 21, 7, N, N, 15, 7, 21, 7, 21, 13));
            case "alert" -> { g.draw(p(12, 3, 22, 20.5, 2, 20.5, 12, 3)); g.draw(p(12, 9.5, 12, 14)); g.fill(new Ellipse2D.Double(11, 16, 2, 2)); }
            case "check" -> g.draw(p(5, 12.5, 10, 17.5, 19, 7));
            case "mail" -> { g.draw(new RoundRectangle2D.Double(3, 5.5, 18, 13, 3, 3)); g.draw(p(3.5, 7, 12, 13, 20.5, 7)); }
            case "tag" -> { g.draw(p(3, 3, 12, 3, 21, 12, 12, 21, 3, 12, 3, 3)); g.fill(new Ellipse2D.Double(6.5, 6.5, 3, 3)); }
            default -> g.draw(new Ellipse2D.Double(4, 4, 16, 16));
        }
    }
}
