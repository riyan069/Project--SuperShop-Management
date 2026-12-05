package com.proyojon.shop.ui;

import com.proyojon.shop.data.Models.NamedValue;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.util.List;

/** Custom-painted, animated charts (no chart library needed). */
public final class Charts {
    private Charts() {}

    private abstract static class Animated extends JComponent {
        double progress;
        private boolean played;
        @Override public void addNotify() {
            super.addNotify();
            if (!played) { played = true; Anim.run(1100, p -> { progress = p; repaint(); }); }
        }
    }

    // ------------------------------------------------------------------ area/line chart
    public static class Line extends Animated {
        private final List<NamedValue> data;
        private int hoverIdx = -1;

        public Line(List<NamedValue> data) {
            this.data = data;
            setPreferredSize(new Dimension(400, 260));
            addMouseMotionListener(new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    Rectangle r = plot();
                    int i = (int) Math.round((e.getX() - r.x) / (double) r.width * (data.size() - 1));
                    int n = Math.max(-1, Math.min(data.size() - 1, i));
                    if (e.getX() < r.x - 10 || e.getX() > r.x + r.width + 10) n = -1;
                    if (n != hoverIdx) { hoverIdx = n; repaint(); }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseExited(MouseEvent e) { hoverIdx = -1; repaint(); }
            });
        }

        private Rectangle plot() { return new Rectangle(46, 14, Math.max(10, getWidth() - 62), Math.max(10, getHeight() - 46)); }

        @Override protected void paintComponent(Graphics g) {
            if (data.isEmpty()) return;
            Graphics2D g2 = Ui.aa(g);
            Rectangle r = plot();
            double max = data.stream().mapToDouble(NamedValue::value).max().orElse(1);
            max = niceMax(max);
            g2.setFont(Theme.small());
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i <= 4; i++) {
                int y = r.y + r.height - (int) (r.height * i / 4.0);
                g2.setColor(Ui.alpha(Theme.border, 170));
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{3f, 5f}, 0));
                g2.drawLine(r.x, y, r.x + r.width, y);
                g2.setColor(Theme.muted);
                String s = Ui.compact(max * i / 4);
                g2.drawString(s, r.x - 10 - fm.stringWidth(s), y + 4);
            }
            int n = data.size();
            Point2D.Double[] pts = new Point2D.Double[n];
            for (int i = 0; i < n; i++)
                pts[i] = new Point2D.Double(r.x + r.width * i / (double) (n - 1), r.y + r.height - r.height * data.get(i).value() / max);
            g2.setColor(Theme.muted);
            for (int i = 0; i < n; i += Math.max(1, n / 7)) {
                String s = data.get(i).name();
                g2.drawString(s, (float) (pts[i].x - fm.stringWidth(s) / 2.0), r.y + r.height + 24);
            }
            Path2D curve = smooth(pts, r.y + r.height);
            Shape oldClip = g2.getClip();
            g2.clip(new Rectangle2D.Double(0, 0, r.x + (r.width + 20) * progress, getHeight()));
            Path2D area = new Path2D.Double(curve);
            area.lineTo(pts[n - 1].x, r.y + r.height); area.lineTo(pts[0].x, r.y + r.height); area.closePath();
            g2.setPaint(new GradientPaint(0, r.y, Ui.alpha(Theme.ACCENT, 90), 0, r.y + r.height, Ui.alpha(Theme.ACCENT, 0)));
            g2.fill(area);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(curve);
            g2.setClip(oldClip);

            if (hoverIdx >= 0) {
                Point2D.Double p = pts[hoverIdx];
                g2.setColor(Ui.alpha(Theme.muted, 120));
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine((int) p.x, r.y, (int) p.x, r.y + r.height);
                g2.setColor(Theme.surface); g2.fill(new Ellipse2D.Double(p.x - 6, p.y - 6, 12, 12));
                g2.setColor(Theme.ACCENT); g2.setStroke(new BasicStroke(3f)); g2.draw(new Ellipse2D.Double(p.x - 5, p.y - 5, 10, 10));
                String t1 = data.get(hoverIdx).name(), t2 = Ui.money(data.get(hoverIdx).value());
                g2.setFont(Theme.font(Font.BOLD, 13f));
                int bw = Math.max(fm.stringWidth(t1), g2.getFontMetrics().stringWidth(t2)) + 24, bh = 44;
                int bx = (int) Math.max(4, Math.min(getWidth() - bw - 4, p.x - bw / 2.0)), by = (int) Math.max(2, p.y - bh - 14);
                Ui.shadow(g2, bx, by, bw, bh, 12, 6, 120);
                g2.setColor(Theme.surface2); g2.fillRoundRect(bx, by, bw, bh, 12, 12);
                g2.setColor(Theme.border); g2.setStroke(new BasicStroke(1f)); g2.drawRoundRect(bx, by, bw, bh, 12, 12);
                g2.setColor(Theme.muted); g2.setFont(Theme.small()); g2.drawString(t1, bx + 12, by + 17);
                g2.setColor(Theme.text); g2.setFont(Theme.font(Font.BOLD, 13f)); g2.drawString(t2, bx + 12, by + 35);
            }
            g2.dispose();
        }

        private static double niceMax(double v) {
            double mag = Math.pow(10, Math.floor(Math.log10(Math.max(v, 1))));
            for (double m : new double[]{1, 2, 2.5, 5, 10}) if (m * mag >= v) return m * mag;
            return v;
        }

        /** Catmull-Rom -> cubic Bezier for a smooth line. */
        private static Path2D smooth(Point2D.Double[] p, double floor) {
            Path2D path = new Path2D.Double();
            path.moveTo(p[0].x, p[0].y);
            for (int i = 0; i < p.length - 1; i++) {
                Point2D.Double p0 = p[Math.max(0, i - 1)], p1 = p[i], p2 = p[i + 1], p3 = p[Math.min(p.length - 1, i + 2)];
                path.curveTo(p1.x + (p2.x - p0.x) / 6, Math.min(floor, p1.y + (p2.y - p0.y) / 6), p2.x - (p3.x - p1.x) / 6, Math.min(floor, p2.y - (p3.y - p1.y) / 6), p2.x, p2.y);
            }
            return path;
        }
    }

    // ------------------------------------------------------------------ donut
    public static class Donut extends Animated {
        private final List<NamedValue> data;
        private final String centerCaption;
        private int hover = -1;

        public Donut(List<NamedValue> data, String centerCaption) {
            this.data = data; this.centerCaption = centerCaption;
            setPreferredSize(new Dimension(400, 220));
            addMouseMotionListener(new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    int idx = -1;
                    for (int i = 0; i < data.size(); i++) {
                        Rectangle lr = legendRow(i);
                        if (lr.contains(e.getPoint())) idx = i;
                    }
                    if (idx == -1) {
                        int s = (int) Math.min(getHeight(), getWidth() * .42) - 20;
                        double cx = 10 + s / 2.0, cy = getHeight() / 2.0, dx = e.getX() - cx, dy = e.getY() - cy;
                        double dist = Math.hypot(dx, dy);
                        if (dist > s * .3 && dist < s / 2.0 + 6) {
                            double ang = Math.toDegrees(Math.atan2(-dy, dx)); ang = (90 - ang + 360) % 360;
                            double total = data.stream().mapToDouble(NamedValue::value).sum(), acc = 0;
                            for (int i = 0; i < data.size(); i++) { acc += data.get(i).value() / total * 360; if (ang <= acc) { idx = i; break; } }
                        }
                    }
                    if (idx != hover) { hover = idx; repaint(); }
                }
            });
            addMouseListener(new MouseAdapter() { @Override public void mouseExited(MouseEvent e) { hover = -1; repaint(); } });
        }

        private Rectangle legendRow(int i) {
            int s = (int) Math.min(getHeight(), getWidth() * .42) - 20;
            int lx = s + 40;
            int top = (getHeight() - data.size() * 26) / 2;
            return new Rectangle(lx - 6, top + i * 26, getWidth() - lx, 26);
        }

        @Override protected void paintComponent(Graphics g) {
            if (data.isEmpty()) return;
            Graphics2D g2 = Ui.aa(g);
            double total = data.stream().mapToDouble(NamedValue::value).sum();
            int s = (int) Math.min(getHeight(), getWidth() * .42) - 20;
            double x = 10, y = (getHeight() - s) / 2.0, start = 90;
            float thick = s * .16f;
            for (int i = 0; i < data.size(); i++) {
                double sweep = -data.get(i).value() / total * 360 * progress;
                boolean h = i == hover;
                double grow = h ? 5 : 0;
                g2.setColor(Theme.PALETTE[i % Theme.PALETTE.length]);
                g2.setStroke(new BasicStroke(thick + (h ? 6 : 0), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                double gap = Math.abs(sweep) > 4 ? 1.5 : 0;
                g2.draw(new Arc2D.Double(x + thick / 2 - grow / 2, y + thick / 2 - grow / 2, s - thick + grow, s - thick + grow, start - gap, sweep + gap * 2 * Math.signum(-sweep) * 0 + gap, Arc2D.OPEN));
                start += sweep;
            }
            String big = hover >= 0 ? Ui.money(data.get(hover).value()) : Ui.money(total * progress);
            String cap = hover >= 0 ? data.get(hover).name() : centerCaption;
            g2.setColor(Theme.text);
            float fs = 17f;
            g2.setFont(Theme.font(Font.BOLD, fs));
            while (g2.getFontMetrics().stringWidth(big) > s * .56 && fs > 10) g2.setFont(Theme.font(Font.BOLD, fs -= 1));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(big, (float) (x + (s - fm.stringWidth(big)) / 2.0), (float) (y + s / 2.0 + 2));
            g2.setColor(Theme.muted); g2.setFont(Theme.small()); fm = g2.getFontMetrics();
            g2.drawString(cap, (float) (x + (s - fm.stringWidth(cap)) / 2.0), (float) (y + s / 2.0 + 20));
            for (int i = 0; i < data.size(); i++) {
                Rectangle lr = legendRow(i);
                if (i == hover) { g2.setColor(Ui.alpha(Theme.muted, 30)); g2.fillRoundRect(lr.x, lr.y, lr.width - 4, lr.height, 10, 10); }
                g2.setColor(Theme.PALETTE[i % Theme.PALETTE.length]);
                g2.fillRoundRect(lr.x + 8, lr.y + 8, 10, 10, 4, 4);
                g2.setColor(Theme.text); g2.setFont(Theme.font(Font.PLAIN, 12.5f));
                g2.drawString(data.get(i).name(), lr.x + 26, lr.y + 18);
                String pct = Math.round(data.get(i).value() / total * 100) + "%";
                g2.setColor(Theme.muted);
                g2.drawString(pct, lr.x + lr.width - 8 - g2.getFontMetrics().stringWidth(pct) - 4, lr.y + 18);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ ranked horizontal bars
    public static class Bars extends Animated {
        private final List<NamedValue> data;
        private final String unit;

        public Bars(List<NamedValue> data, String unit) {
            this.data = data; this.unit = unit;
            setPreferredSize(new Dimension(300, data.size() * 46 + 6));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            double max = data.stream().mapToDouble(NamedValue::value).max().orElse(1);
            for (int i = 0; i < data.size(); i++) {
                int y = i * 46;
                g2.setFont(Theme.font(Font.PLAIN, 12.5f));
                g2.setColor(Theme.text);
                g2.drawString(data.get(i).name(), 0, y + 14);
                String v = (int) data.get(i).value() + " " + unit;
                g2.setColor(Theme.muted);
                g2.drawString(v, getWidth() - g2.getFontMetrics().stringWidth(v), y + 14);
                g2.setColor(Ui.alpha(Theme.muted, 40));
                g2.fillRoundRect(0, y + 22, getWidth(), 10, 10, 10);
                double w = getWidth() * data.get(i).value() / max * Math.min(1, Math.max(0, progress * 1.2 - i * .06));
                g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, getWidth(), 0, Theme.INFO));
                g2.fillRoundRect(0, y + 22, Math.max(10, (int) w), 10, 10, 10);
            }
            g2.dispose();
        }
    }
}
