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
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            for (P p : c.parts) {
                p.pos[0] += p.vel[0]; p.pos[1] += p.vel[1];
                p.vel[1] += .45; p.vel[0] *= .985;
            }
            c.repaint();
            if (System.nanoTime() - c.start > 2_800_000_000L) { t.stop(); lp.remove(c); lp.repaint(); }
        });
        t.start();
    }

    @Override public boolean contains(int x, int y) { return false; } // never steal mouse events

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        double age = (System.nanoTime() - start) / 1e9;
        float fade = (float) Math.max(0, Math.min(1, (2.8 - age) / .8));
        g2.setComposite(AlphaComposite.SrcOver.derive(fade));
        for (P p : parts) {
            Graphics2D s = (Graphics2D) g2.create();
            s.translate(p.pos[0], p.pos[1]);
            s.rotate(p.rot + p.spin * age * 30);
            s.setColor(p.color);
            s.fillRect((int) (-p.size / 2), (int) (-p.size / 4), (int) p.size, (int) (p.size / 2) + 1);
            s.dispose();
        }
        g2.dispose();
    }
}
