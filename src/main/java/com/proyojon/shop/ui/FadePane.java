package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Holds one child at a time and cross-fades (with a small upward slide) when it is replaced. */
public class FadePane extends JPanel {
    private BufferedImage ghost;
    private float alpha;
    private int slide;
    private boolean slideUp = true;
    private Timer timer;

    public FadePane() { super(new BorderLayout()); setOpaque(true); }

    private BufferedImage snapshot() {
        Component old = getComponentCount() > 0 ? getComponent(0) : null;
        if (old == null || getWidth() <= 0 || getHeight() <= 0 || !isShowing()) return null;
        GraphicsConfiguration gc = getGraphicsConfiguration();
        BufferedImage img = gc != null ? gc.createCompatibleImage(getWidth(), getHeight(), Transparency.TRANSLUCENT)
                : new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        old.paint(g);
        g.dispose();
        return img;
    }

    /** Captures the current content and removes it, so a theme/L&F change never has to touch the old view. */
    public void freeze() {
        if (timer != null) timer.stop();
        ghost = snapshot();
        removeAll();
    }

    public void show(JComponent next) { show(next, true); }

    public void show(JComponent next, boolean slideUp) {
        if (timer != null) timer.stop();
        if (getComponentCount() > 0) ghost = snapshot();   // otherwise keep a ghost taken by freeze()
        removeAll();
        add(next, BorderLayout.CENTER);
        validate();
        this.slideUp = slideUp;
        if (ghost == null) { repaint(); return; }
        alpha = 1; slide = 0;
        timer = Anim.run(320, p -> { alpha = (float) (1 - p); slide = slideUp ? (int) (-14 * p) : 0; repaint(); }, () -> { ghost = null; repaint(); });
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
