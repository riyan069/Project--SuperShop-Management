package com.proyojon.shop.view;

import com.proyojon.shop.data.Models.*;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Animated KPI cards, revenue trend, category mix, leaderboards and alerts. */
public class AdminDashboardPage extends JPanel {
    public AdminDashboardPage() {
        setLayout(new BorderLayout());
        setOpaque(false);
        Kpis k = Repo.Stats.kpis();
        List<NamedValue> rev = Repo.Stats.revenueByDay(14);
        double prev = rev.subList(0, 7).stream().mapToDouble(NamedValue::value).sum();
        double last = rev.subList(7, 14).stream().mapToDouble(NamedValue::value).sum();
        double delta = prev == 0 ? 0 : (last - prev) / prev * 100;

        VPanel col = new VPanel();
        col.setBorder(BorderFactory.createEmptyBorder(10, 32, 28, 32));

        JPanel kpis = Ui.transparent(new GridLayout(1, 4, 16, 0));
        kpis.add(kpi("Total revenue", "trend", Theme.ACCENT, k.revenue(), v -> Ui.money(v), (delta >= 0 ? "+" : "") + Math.round(delta) + "% vs last week", delta >= 0 ? Theme.ACCENT : Theme.DANGER));
        kpis.add(kpi("Orders", "receipt", Theme.INFO, k.orders(), v -> String.valueOf((int) v), "all time", Theme.muted));
        kpis.add(kpi("Customers", "users", Theme.VIOLET, k.customers(), v -> String.valueOf((int) v), "registered", Theme.muted));
        kpis.add(kpi("Low stock", "alert", k.lowStock() > 0 ? Theme.WARN : Theme.ACCENT, k.lowStock(), v -> String.valueOf((int) v), "of " + k.products() + " products", Theme.muted));
        full(kpis, 150);
        col.add(kpis);
        col.add(Box.createVerticalStrut(18));

        JPanel row2 = Ui.transparent(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1; gc.insets = new Insets(0, 0, 0, 16);
        gc.gridx = 0; gc.weightx = 1.55;
        row2.add(panel("Revenue - last 14 days", "Hover the chart for daily figures", new Charts.Line(rev)), gc);
        gc.gridx = 1; gc.weightx = 1; gc.insets = new Insets(0, 0, 0, 0);
        row2.add(panel("Sales by category", "Share of revenue", new Charts.Donut(Repo.Stats.salesByCategory(), "total sales")), gc);
        full(row2, 330);
        col.add(row2);
        col.add(Box.createVerticalStrut(18));

        JPanel row3 = Ui.transparent(new GridLayout(1, 3, 16, 0));
        row3.add(panel("Top sellers", "Units sold", new Charts.Bars(Repo.Stats.topProducts(5), "sold")));
        row3.add(panel("Stock alerts", "Reorder soon", lowStock()));
        row3.add(panel("Recent orders", "Latest activity", recent()));
        full(row3, 320);
        col.add(row3);
        add(VPanel.scroll(col));
    }

    private static void full(JComponent c, int h) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setPreferredSize(new Dimension(10, h));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
    }

    private JComponent kpi(String label, String icon, Color color, double value, java.util.function.DoubleFunction<String> fmt, String note, Color noteColor) {
        Card c = new Card(new BorderLayout(0, 8), 18);
        JPanel top = Ui.transparent(new BorderLayout());
        top.add(Ui.label(label, Theme.font(Font.BOLD, 12.5f), Theme.muted), BorderLayout.WEST);
        JComponent ic = new JComponent() {
            { setPreferredSize(new Dimension(38, 38)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Ui.alpha(color, 36)); g2.fillRoundRect(0, 0, 38, 38, 12, 12);
                Icons.of(icon, 19, color).paintIcon(this, g2, 9, 9);
                g2.dispose();
            }
        };
        top.add(ic, BorderLayout.EAST);
        c.add(top, BorderLayout.NORTH);
        Counter n = new Counter();
        n.countTo(value, fmt);
        c.add(n, BorderLayout.CENTER);
        c.add(Ui.label(note, Theme.font(Font.BOLD, 12f), noteColor), BorderLayout.SOUTH);
        return c.hoverable();
    }

    private JComponent panel(String title, String sub, JComponent body) {
        Card c = new Card(new BorderLayout(0, 10), 18);
        JPanel h = Ui.transparent(new GridLayout(2, 1));
        h.add(Ui.label(title, Theme.font(Font.BOLD, 15f), Theme.text));
        h.add(Ui.label(sub, Theme.small(), Theme.muted));
        c.add(h, BorderLayout.NORTH);
        c.add(body, BorderLayout.CENTER);
        return c;
    }

    private JComponent lowStock() {
        VPanel v = new VPanel();
        List<Product> low = Repo.Stats.lowStock(6);
        if (low.isEmpty()) v.add(Ui.label("All products are well stocked.", Theme.body(), Theme.muted));
        for (Product p : low) {
            JPanel r = Ui.transparent(new BorderLayout(8, 0));
            r.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            JPanel n = Ui.transparent(new GridLayout(2, 1));
            n.add(Ui.label(p.name(), Theme.font(Font.BOLD, 12.5f), Theme.text));
            n.add(Ui.label(p.categoryName(), Theme.small(), Theme.muted));
            r.add(n, BorderLayout.CENTER);
            r.add(new Pill(p.stock() == 0 ? "Out" : p.stock() + " left", p.stock() <= 3 ? Theme.DANGER : Theme.WARN), BorderLayout.EAST);
            r.setAlignmentX(LEFT_ALIGNMENT);
            r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            v.add(r);
        }
        return v;
    }

    private JComponent recent() {
        VPanel v = new VPanel();
        List<OrderRow> orders = Repo.Orders.list(0);
        for (int i = 0; i < Math.min(6, orders.size()); i++) {
            OrderRow o = orders.get(i);
            JPanel r = Ui.transparent(new BorderLayout(8, 0));
            r.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            r.add(new Avatar(o.customer(), 30), BorderLayout.WEST);
            JPanel n = Ui.transparent(new GridLayout(2, 1));
            n.add(Ui.label(o.customer(), Theme.font(Font.BOLD, 12.5f), Theme.text));
            n.add(Ui.label(Ui.orderNo(o.id()) + "  -  " + Ui.date(o.createdAt()).substring(0, 6), Theme.small(), Theme.muted));
            r.add(n, BorderLayout.CENTER);
            r.add(Ui.label(Ui.money(o.total()), Theme.font(Font.BOLD, 12.5f), Theme.text), BorderLayout.EAST);
            r.setAlignmentX(LEFT_ALIGNMENT);
            r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            v.add(r);
        }
        return v;
    }
}
