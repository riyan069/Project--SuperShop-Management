package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Non-blocking notification that slides in at the top-right of the window. */
public final class Toast {
    private Toast() {}

    public enum Type { SUCCESS, ERROR, INFO }
    private static final List<JComponent> ACTIVE = new ArrayList<>();

    public static void show(Component anchor, String message, Type type) {
        JRootPane root = SwingUtilities.getRootPane(anchor);
        if (root == null) return;
        Color c = switch (type) { case SUCCESS -> Theme.ACCENT; case ERROR -> Theme.DANGER; case INFO -> Theme.INFO; };
        String icon = switch (type) { case SUCCESS -> "check"; case ERROR -> "alert"; case INFO -> "tag"; };

        JPanel t = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                Ui.shadow(g2, 6, 6, getWidth() - 12, getHeight() - 12, 16, 6, 110);
                g2.setColor(Theme.surface);
                g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 16, 16);
                g2.setColor(c);
                g2.fillRoundRect(6, 6, 4, getHeight() - 12, 4, 4);
                g2.setColor(Theme.border);
                g2.drawRoundRect(6, 6, getWidth() - 13, getHeight() - 13, 16, 16);
                g2.dispose();
            }
        };
        t.setOpaque(false);
        t.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 16));
        t.add(new JLabel(Icons.of(icon, 18, c)));
        t.add(Ui.label(message, Theme.font(Font.PLAIN, 13.5f), Theme.text));
        Dimension pref = t.getPreferredSize();
        final Dimension d = new Dimension(Math.min(pref.width + 10, 460), pref.height);
        t.setSize(d);

        JLayeredPane lp = root.getLayeredPane();
        int slot = ACTIVE.size();
        ACTIVE.add(t);
        int targetY = 18 + slot * (d.height + 4);
        int x = lp.getWidth() - d.width - 18;
        t.setLocation(lp.getWidth(), targetY);
        lp.add(t, JLayeredPane.POPUP_LAYER);
        Anim.run(380, p -> t.setLocation((int) (lp.getWidth() - (d.width + 18) * p), targetY), () -> {
            Timer hold = new Timer(2600, e -> Anim.run(260, p -> t.setLocation((int) (x + (d.width + 30) * p), targetY), () -> {
                lp.remove(t); lp.repaint(); ACTIVE.remove(t);
            }));
            hold.setRepeats(false); hold.start();
        });
    }

    public static void ok(Component a, String m) { show(a, m, Type.SUCCESS); }
    public static void err(Component a, String m) { show(a, m, Type.ERROR); }
    public static void info(Component a, String m) { show(a, m, Type.INFO); }
}
