package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Celebration overlay shown after a successful checkout. */
public final class Confetti extends JComponent {
    private record P(double[] pos, double[] vel, Color color, double size, double rot, double spin) {}

    private final List<P> parts = new ArrayList<>();
    private final Rectangle box = new Rectangle(0, 0, 0, 0);
    private final long start = System.nanoTime();

    private Confetti(int w, int h) {
        Random r = new Random();
        for (int i = 0; i < 170; i++) {
            double angle = -Math.PI / 2 + (r.nextDouble() - .5) * 1.6;
            double speed = 9 + r.nextDouble() * 14;
            parts.add(new P(new double[]{w / 2.0 + (r.nextDouble() - .5) * 200, h * .62},
                    new double[]{Math.cos(angle) * speed, Math.sin(angle) * speed},
                    Theme.PALETTE[r.nextInt(Theme.PALETTE.length)], 6 + r.nextDouble() * 7, r.nextDouble() * 6, (r.nextDouble() - .5) * .5));
        }
    }

    public static void burst(Component anchor) {
        JRootPane root = SwingUtilities.getRootPane(anchor);
        if (root == null) return;
        JLayeredPane lp = root.getLayeredPane();
        Confetti c = new Confetti(lp.getWidth(), lp.getHeight());
        c.setBounds(0, 0, lp.getWidth(), lp.getHeight());
        lp.add(c, JLayeredPane.DRAG_LAYER);
        long[] last = {System.nanoTime()};
        Timer t = new Timer(10, null);
        t.setCoalesce(true);
        t.addActionListener(e -> {
            long now = System.nanoTime();
            double k = Math.min(4, (now - last[0]) / 16e6);   // frame-rate independent: 1.0 == one 16ms tick
            last[0] = now;
            double drag = Math.pow(.985, k);
            Rectangle dirty = new Rectangle(c.box);
            int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
            for (P p : c.parts) {
                p.pos[0] += p.vel[0] * k; p.pos[1] += p.vel[1] * k;
                p.vel[1] += .45 * k; p.vel[0] *= drag;
                int r = (int) p.size + 2;
                minX = Math.min(minX, (int) p.pos[0] - r); maxX = Math.max(maxX, (int) p.pos[0] + r);
                minY = Math.min(minY, (int) p.pos[1] - r); maxY = Math.max(maxY, (int) p.pos[1] + r);
            }
            c.box.setBounds(minX, minY, maxX - minX, maxY - minY);
            c.repaint(dirty.union(c.box));
            if (now - c.start > 2_800_000_000L) { t.stop(); lp.remove(c); lp.repaint(dirty.union(c.box)); }
        });
        t.start();
    }

    @Override public boolean contains(int x, int y) { return false; } // never steal mouse events

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        double age = (System.nanoTime() - start) / 1e9;
        float fade = (float) Math.max(0, Math.min(1, (2.8 - age) / .8));
        g2.setComposite(AlphaComposite.SrcOver.derive(fade));
        java.awt.geom.AffineTransform base = g2.getTransform();
        Rectangle clip = g2.getClipBounds();
        for (P p : parts) {
            if (clip != null && !clip.intersects(p.pos[0] - p.size, p.pos[1] - p.size, p.size * 2, p.size * 2)) continue;
            g2.setTransform(base);
            g2.translate(p.pos[0], p.pos[1]);
            g2.rotate(p.rot + p.spin * age * 30);
            g2.setColor(p.color);
            g2.fillRect((int) (-p.size / 2), (int) (-p.size / 4), (int) p.size, (int) (p.size / 2) + 1);
        }
        g2.setTransform(base);
        g2.dispose();
    }
}
