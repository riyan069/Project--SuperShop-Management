package com.proyojon.shop.view;

import com.proyojon.shop.data.Models.*;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Order fulfilment: filter by status, update status, inspect line items. */
public class AdminOrdersPage extends JPanel {
    private final DefaultTableModel model = Tables.model("Order", "Customer", "Date", "Items", "Payment", "Total", "Status");
    private final JTable table = Tables.create(model);
    private List<OrderRow> rows = List.of();
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"All statuses", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"});
    private final JLabel count = Ui.label("", Theme.body(), Theme.muted);

    public AdminOrdersPage() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 32, 28, 32));
        filter.addActionListener(e -> load());

        Btn view = new Btn("View details", "receipt", Btn.Kind.SECONDARY);
        Btn status = new Btn("Update status", "check", Btn.Kind.PRIMARY);
        view.addActionListener(e -> details());
        JPopupMenu menu = new JPopupMenu();
        for (String s : Repo.Orders.STATUSES) {
            JMenuItem mi = new JMenuItem("Mark as " + s.charAt(0) + s.substring(1).toLowerCase());
            mi.addActionListener(e -> setStatus(s));
            menu.add(mi);
        }
        status.addActionListener(e -> { if (selected() != null) menu.show(status, 0, status.getHeight() + 4); });
        table.setComponentPopupMenu(menu);

        JPanel left = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.add(filter);
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(view); right.add(status);
        JPanel bar = Ui.transparent(new BorderLayout());
        bar.add(left, BorderLayout.WEST); bar.add(right, BorderLayout.EAST);
        add(bar, BorderLayout.NORTH);

        table.getColumnModel().getColumn(6).setCellRenderer(new Tables.PillCol(Pill::statusColor));
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) details(); } });
        add(Tables.wrap(table), BorderLayout.CENTER);
        add(count, BorderLayout.SOUTH);
        load();
    }

    private void load() {
        String f = (String) filter.getSelectedItem();
        rows = Repo.Orders.list(0).stream().filter(o -> f.startsWith("All") || o.status().equals(f)).toList();
        model.setRowCount(0);
        for (OrderRow o : rows) model.addRow(new Object[]{Ui.orderNo(o.id()), o.customer(), Ui.date(o.createdAt()), o.itemCount(), o.payment(), o.total(), o.status()});
        count.setText(rows.size() + " orders");
    }

    private OrderRow selected() {
        int r = table.getSelectedRow();
        if (r < 0) { Toast.info(this, "Select an order first"); return null; }
        return rows.get(table.convertRowIndexToModel(r));
    }

    private void setStatus(String s) {
        OrderRow o = selected();
        if (o == null) return;
        Repo.Orders.setStatus(o.id(), s);
        load();
        Toast.ok(this, "Order " + Ui.orderNo(o.id()) + " marked " + s.toLowerCase());
    }

    private void details() {
        OrderRow o = selected();
        if (o == null) return;
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), "Order " + Ui.orderNo(o.id()), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        JPanel head = new JPanel(new GridLayout(0, 1, 0, 4));
        head.add(Ui.label("Order " + Ui.orderNo(o.id()), Theme.font(Font.BOLD, 20f), Theme.text));
        head.add(Ui.label(o.customer() + "  |  " + Ui.date(o.createdAt()) + "  |  " + o.payment(), Theme.body(), Theme.muted));
        p.add(head, BorderLayout.NORTH);
        DefaultTableModel m = Tables.model("Item", "Qty", "Price", "Subtotal");
        for (OrderItem it : Repo.Orders.items(o.id())) m.addRow(new Object[]{it.name(), it.qty(), it.price(), it.price() * it.qty()});
        JTable t = Tables.create(m);
        t.setRowHeight(40);
        JScrollPane sp = Tables.wrap(t);
        sp.setPreferredSize(new Dimension(520, 190));
        p.add(sp, BorderLayout.CENTER);
        JPanel foot = new JPanel(new BorderLayout());
        foot.add(new Pill(o.status(), Pill.statusColor(o.status())), BorderLayout.WEST);
        foot.add(Ui.label("Total  " + Ui.money(o.total()), Theme.font(Font.BOLD, 17f), Theme.text), BorderLayout.EAST);
        p.add(foot, BorderLayout.SOUTH);
        d.setContentPane(p);
        d.pack(); d.setLocationRelativeTo(this); d.setVisible(true);
    }
}
