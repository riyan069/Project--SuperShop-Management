package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Holds one child at a time and cross-fades (with a small upward slide) when it is replaced. */
public class FadePane extends JPanel {
    private BufferedImage ghost;
    private float alpha;
    private int slide;
    private Timer timer;

    public FadePane() { super(new BorderLayout()); setOpaque(true); }

    public void show(JComponent next) {
        if (timer != null) timer.stop();
        ghost = null;
        Component old = getComponentCount() > 0 ? getComponent(0) : null;
        if (old != null && getWidth() > 0 && getHeight() > 0 && isShowing()) {
            ghost = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = ghost.createGraphics();
            old.paint(g);
            g.dispose();
        }
        removeAll();
        add(next, BorderLayout.CENTER);
        revalidate();
        if (ghost == null) { repaint(); return; }
        alpha = 1;
        timer = Anim.run(320, p -> { alpha = (float) (1 - p); slide = (int) (-14 * p); repaint(); }, () -> { ghost = null; repaint(); });
    }

    @Override public void paint(Graphics g) {
        super.paint(g);
        if (ghost != null && alpha > 0.01f) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
            g2.drawImage(ghost, 0, slide, null);
            g2.dispose();
        }
    }
}
