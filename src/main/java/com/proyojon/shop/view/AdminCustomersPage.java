package com.proyojon.shop.view;

import com.proyojon.shop.data.Models.CustomerRow;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminCustomersPage extends JPanel {
    public AdminCustomersPage() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 32, 28, 32));
        List<CustomerRow> rows = Repo.Users.customers();
        DefaultTableModel m = Tables.model("Customer", "Email", "Orders", "Total spent", "Joined");
        for (CustomerRow r : rows) m.addRow(new Object[]{r.user().displayName(), r.user().email(), r.orders(), r.spent(), Ui.date(r.user().createdAt()).substring(0, 12)});
        JTable t = Tables.create(m);
        t.getColumnModel().getColumn(0).setPreferredWidth(260);
        t.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                CustomerRow cr = rows.get(tb.convertRowIndexToModel(r));
                JPanel p = new JPanel(new BorderLayout(12, 0));
                p.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 8));
                p.setBackground(s ? tb.getSelectionBackground() : Theme.surface);
                JPanel w = new JPanel(new GridBagLayout()); w.setOpaque(false); w.add(new Avatar(cr.user().displayName(), 34));
                p.add(w, BorderLayout.WEST);
                JPanel n = new JPanel(new GridLayout(2, 1)); n.setOpaque(false);
                n.add(Ui.label(cr.user().displayName(), Theme.font(Font.BOLD, 13f), Theme.text));
                n.add(Ui.label("@" + cr.user().username(), Theme.small(), Theme.muted));
                p.add(n, BorderLayout.CENTER);
                return p;
            }
        });
        add(Tables.wrap(t), BorderLayout.CENTER);
    }
}
