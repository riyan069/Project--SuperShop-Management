package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;

public class Avatar extends JComponent {
    private final String initials;
    private final int size;

    public Avatar(String name, int size) {
        this.initials = Ui.initials(name); this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, size, size, Theme.INFO));
        g2.fillOval(0, 0, size, size);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(Font.BOLD, size * .38f));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initials, (size - fm.stringWidth(initials)) / 2, (size + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
