package com.proyojon.shop.view;

import com.proyojon.shop.data.Models.*;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Customer order history with a delivery progress tracker. */
public class MyOrdersPage extends JPanel {
    public MyOrdersPage(User user) {
        setLayout(new BorderLayout());
        setOpaque(false);
        VPanel col = new VPanel();
        col.setBorder(BorderFactory.createEmptyBorder(10, 32, 28, 32));
        List<OrderRow> orders = Repo.Orders.list(user.id());
        if (orders.isEmpty()) {
            JPanel e = Ui.transparent(new GridBagLayout());
            JPanel in = Ui.transparent(new GridLayout(0, 1, 0, 8));
            in.add(new JLabel(Icons.of("receipt", 48, Theme.muted), SwingConstants.CENTER));
            JLabel l = Ui.label("No orders yet", Theme.h2(), Theme.text); l.setHorizontalAlignment(SwingConstants.CENTER); in.add(l);
            JLabel s = Ui.label("Your purchases will show up here.", Theme.body(), Theme.muted); s.setHorizontalAlignment(SwingConstants.CENTER); in.add(s);
            e.add(in);
            add(e);
            return;
        }
        for (OrderRow o : orders) { col.add(card(o)); col.add(Box.createVerticalStrut(14)); }
        add(VPanel.scroll(col));
    }

    private JComponent card(OrderRow o) {
        Card c = new Card(new BorderLayout(0, 12), 18);
        JPanel head = Ui.transparent(new BorderLayout());
        JPanel l = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        l.add(Ui.label("Order " + Ui.orderNo(o.id()), Theme.font(Font.BOLD, 16f), Theme.text));
        l.add(Box.createHorizontalStrut(12));
        l.add(new Pill(o.status(), Pill.statusColor(o.status())));
        head.add(l, BorderLayout.WEST);
        head.add(Ui.label(Ui.money(o.total()), Theme.font(Font.BOLD, 18f), Theme.text), BorderLayout.EAST);
        c.add(head, BorderLayout.NORTH);

        JPanel mid = Ui.transparent(new BorderLayout(0, 10));
        StringBuilder sb = new StringBuilder("<html>");
        for (OrderItem it : Repo.Orders.items(o.id()))
            sb.append(it.qty()).append(" &times; ").append(it.name()).append("<font color='").append(Theme.hex(Theme.muted)).append("'> &nbsp;").append(Ui.money(it.price() * it.qty())).append("</font><br>");
        JLabel items = new JLabel(sb.toString());
        items.setFont(Theme.body()); items.setForeground(Theme.text);
        mid.add(items, BorderLayout.CENTER);
        mid.add(Ui.label(Ui.date(o.createdAt()) + "   |   " + o.payment(), Theme.small(), Theme.muted), BorderLayout.SOUTH);
        c.add(mid, BorderLayout.CENTER);
        if (!o.status().equals("CANCELLED")) c.add(new Tracker(o.status()), BorderLayout.SOUTH);
        return c;
    }

    private static class Tracker extends JComponent {
        private final int step;
        private double prog;
        Tracker(String status) {
            step = switch (status) { case "PROCESSING" -> 0; case "SHIPPED" -> 1; default -> 2; };
            setPreferredSize(new Dimension(10, 54));
        }
        @Override public void addNotify() { super.addNotify(); Anim.run(900, p -> { prog = p; repaint(); }); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            String[] names = {"Processing", "Shipped", "Delivered"};
            int w = getWidth() - 80, x0 = 40, y = 12;
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Ui.alpha(Theme.muted, 60)); g2.drawLine(x0, y, x0 + w, y);
            g2.setColor(Theme.ACCENT); g2.drawLine(x0, y, x0 + (int) (w * step / 2.0 * prog), y);
            for (int i = 0; i < 3; i++) {
                int x = x0 + w * i / 2;
                boolean done = i <= step * prog + .001;
                g2.setColor(done ? Theme.ACCENT : Theme.surface2); g2.fillOval(x - 9, y - 9, 18, 18);
                g2.setColor(done ? Theme.ACCENT : Ui.alpha(Theme.muted, 90)); g2.drawOval(x - 9, y - 9, 18, 18);
                if (done) { g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g2.drawPolyline(new int[]{x - 4, x - 1, x + 4}, new int[]{y, y + 3, y - 3}, 3); g2.setStroke(new BasicStroke(3f)); }
                g2.setFont(Theme.font(i == step ? Font.BOLD : Font.PLAIN, 12f));
                g2.setColor(i <= step ? Theme.text : Theme.muted);
                int sw = g2.getFontMetrics().stringWidth(names[i]);
                g2.drawString(names[i], x - sw / 2, y + 34);
            }
            g2.dispose();
        }
    }
}
