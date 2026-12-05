package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;

/** Small tinted status badge. */
public class Pill extends JLabel {
    private final Color color;

    public Pill(String text, Color color) {
        super(text);
        this.color = color;
        setFont(Theme.font(Font.BOLD, 11f));
        setForeground(color);
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        setOpaque(false);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        g2.setColor(Ui.alpha(color, Theme.dark ? 38 : 30));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    public static Color statusColor(String status) {
        return switch (status) {
            case "DELIVERED" -> Theme.ACCENT; case "SHIPPED" -> Theme.INFO;
            case "PROCESSING" -> Theme.WARN; default -> Theme.DANGER;
        };
    }
}
