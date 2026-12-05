package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Rounded surface with a soft shadow; optional hover glow. */
public class Card extends JPanel {
    private static final int SH = 8;
    protected double lift;
    private Timer anim;
    private final int arc;

    public Card(LayoutManager lm, int pad) { this(lm, pad, 18); }

    public Card(LayoutManager lm, int pad, int arc) {
        super(lm);
        this.arc = arc;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(pad + SH, pad + SH, pad + SH + 3, pad + SH));
    }

    /** Call after the content has been added. */
    public Card hoverable() {
        Ui.hover(this, in -> {
            if (anim != null) anim.stop();
            double from = lift;
            anim = Anim.run(180, t -> { lift = from + ((in ? 1 : 0) - from) * t; repaint(); });
        });
        return this;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int x = SH, y = SH, w = getWidth() - 2 * SH, h = getHeight() - 2 * SH - 3;
        if (!Theme.dark) Ui.shadow(g2, x, y, w, h, arc, 7 + (int) (lift * 4), 60 + (int) (lift * 40));
        g2.setColor(Theme.surface);
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
        g2.setColor(Ui.lerp(Theme.border, Theme.ACCENT, lift * .8));
        g2.draw(new RoundRectangle2D.Double(x + .5, y + .5, w - 1, h - 1, arc, arc));
        g2.dispose();
    }
}
