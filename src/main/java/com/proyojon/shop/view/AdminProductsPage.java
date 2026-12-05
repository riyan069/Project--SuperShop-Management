package com.proyojon.shop.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.proyojon.shop.data.Models.*;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Catalogue management: search, filter, add / edit / delete, CSV export. */
public class AdminProductsPage extends JPanel {
    private final DefaultTableModel model = Tables.model("Product", "Category", "SKU", "Price", "Stock");
    private final JTable table = Tables.create(model);
    private List<Product> rows = List.of();
    private final JTextField search = new JTextField();
    private final JComboBox<Object> filter = new JComboBox<>();
    private final JLabel count = Ui.label("", Theme.body(), Theme.muted);
    private final Timer debounce = new Timer(220, e -> load());

    public AdminProductsPage() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 32, 28, 32));
        debounce.setRepeats(false);

        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search by name or SKU...");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of("search", 16, Theme.muted));
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        search.setPreferredSize(new Dimension(260, 42));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { debounce.restart(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { debounce.restart(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { debounce.restart(); }
        });
        filter.addItem("All categories");
        Repo.Catalog.categories().forEach(filter::addItem);
        filter.addActionListener(e -> load());

        Btn add = new Btn("Add product", "plus", Btn.Kind.PRIMARY);
        Btn edit = new Btn("Edit", "edit", Btn.Kind.SECONDARY);
        Btn del = new Btn("Delete", "trash", Btn.Kind.DANGER);
        Btn csv = new Btn("Export", "download", Btn.Kind.SECONDARY);
        add.addActionListener(e -> openDialog(null));
        edit.addActionListener(e -> editSelected());
        del.addActionListener(e -> deleteSelected());
        csv.addActionListener(e -> export());

        JPanel left = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.add(search); left.add(filter);
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(csv); right.add(edit); right.add(del); right.add(add);
        JPanel bar = Ui.transparent(new BorderLayout());
        bar.add(left, BorderLayout.WEST); bar.add(right, BorderLayout.EAST);
        add(bar, BorderLayout.NORTH);

        table.getColumnModel().getColumn(0).setCellRenderer(new ProductCell());
        table.getColumnModel().getColumn(0).setPreferredWidth(320);
        table.getColumnModel().getColumn(1).setCellRenderer(new Tables.PillCol(n -> rows.stream().filter(p -> p.categoryName().equals(n)).findFirst()
                .map(p -> ProductArt.tint(p.categoryIcon())).orElse(Theme.ACCENT)));
        table.getColumnModel().getColumn(4).setCellRenderer(new Tables.PillCol(s -> {
            int n = Integer.parseInt(s.replaceAll("[^0-9]", ""));
            return n == 0 ? Theme.DANGER : n <= Repo.LOW_STOCK ? Theme.WARN : Theme.ACCENT;
        }));
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editSelected(); }
        });
        JPopupMenu menu = new JPopupMenu();
        JMenuItem mi = new JMenuItem("Edit product"); mi.addActionListener(e -> editSelected());
        JMenuItem md = new JMenuItem("Delete product"); md.addActionListener(e -> deleteSelected());
        menu.add(mi); menu.add(md);
        table.setComponentPopupMenu(menu);
        add(Tables.wrap(table), BorderLayout.CENTER);
        add(count, BorderLayout.SOUTH);
        load();
    }

    private void load() {
        Object f = filter.getSelectedItem();
        int cat = f instanceof Category c ? c.id() : 0;
        rows = Repo.Catalog.search(cat, search.getText(), "name");
        model.setRowCount(0);
        for (Product p : rows) model.addRow(new Object[]{p.name(), p.categoryName(), p.sku(), p.price(), p.stock() + " units"});
        count.setText(rows.size() + " products");
    }

    private Product selected() {
        int r = table.getSelectedRow();
        if (r < 0) { Toast.info(this, "Select a product first"); return null; }
        return rows.get(table.convertRowIndexToModel(r));
    }

    private void editSelected() { Product p = selected(); if (p != null) openDialog(p); }

    private void deleteSelected() {
        Product p = selected();
        if (p == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete \"" + p.name() + "\"? Past orders keep their line items.", "Delete product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) { Repo.Catalog.delete(p.id()); load(); Toast.ok(this, "Product deleted"); }
    }

    private void openDialog(Product p) {
        boolean isNew = p == null;
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), isNew ? "Add product" : "Edit product", Dialog.ModalityType.APPLICATION_MODAL);
        JTextField name = new JTextField(isNew ? "" : p.name());
        JTextField sku = new JTextField(isNew ? "PRY-" + (1000 + (int) (Math.random() * 9000)) : p.sku());
        JComboBox<Category> cat = new JComboBox<>(Repo.Catalog.categories().toArray(new Category[0]));
        if (!isNew) for (int i = 0; i < cat.getItemCount(); i++) if (cat.getItemAt(i).id() == p.categoryId()) cat.setSelectedIndex(i);
        JSpinner price = new JSpinner(new SpinnerNumberModel(isNew ? 9.99 : p.price(), 0.01, 100000.0, 0.5));
        JSpinner stock = new JSpinner(new SpinnerNumberModel(isNew ? 20 : p.stock(), 0, 1000000, 1));
        JTextArea desc = new JTextArea(isNew ? "" : p.description(), 3, 20);
        desc.setLineWrap(true); desc.setWrapStyleWord(true);
        JLabel err = Ui.label(" ", Theme.small(), Theme.DANGER);

        JPanel f = new JPanel(new GridBagLayout());
        f.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; g.gridwidth = 2; g.gridx = 0; g.insets = new Insets(0, 0, 14, 0);
        f.add(Ui.label(isNew ? "New product" : "Edit product", Theme.font(Font.BOLD, 20f), Theme.text), g);
        String[] labels = {"Name", "Category", "SKU", "Price ($)", "Stock (units)", "Description"};
        JComponent[] comps = {name, cat, sku, price, stock, new JScrollPane(desc)};
        g.gridwidth = 1;
        for (int i = 0; i < labels.length; i++) {
            g.gridy = i + 1; g.gridx = 0; g.weightx = 0; g.insets = new Insets(0, 0, 12, 16);
            f.add(Ui.label(labels[i], Theme.body(), Theme.muted), g);
            g.gridx = 1; g.weightx = 1; g.insets = new Insets(0, 0, 12, 0);
            comps[i].setPreferredSize(new Dimension(300, i == 5 ? 76 : 40));
            f.add(comps[i], g);
        }
        g.gridy = 8; g.gridx = 0; g.gridwidth = 2; f.add(err, g);
        Btn cancel = new Btn("Cancel", Btn.Kind.SECONDARY), save = new Btn(isNew ? "Create product" : "Save changes", "check", Btn.Kind.PRIMARY);
        cancel.addActionListener(e -> d.dispose());
        save.addActionListener(e -> {
            if (name.getText().isBlank()) { err.setText("Product name is required."); return; }
            Category c = (Category) cat.getSelectedItem();
            Repo.Catalog.save(new Product(isNew ? 0 : p.id(), name.getText().trim(), c.id(), c.name(), c.icon(),
                    ((Number) price.getValue()).doubleValue(), ((Number) stock.getValue()).intValue(), sku.getText().trim(), desc.getText().trim()));
            d.dispose(); load(); Toast.ok(this, isNew ? "Product created" : "Changes saved");
        });
        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bp.add(cancel); bp.add(save);
        g.gridy = 9; g.insets = new Insets(8, 0, 0, 0); f.add(bp, g);
        d.setContentPane(f);
        d.pack(); d.setLocationRelativeTo(this); d.getRootPane().setDefaultButton(save);
        d.setVisible(true);
    }

    private void export() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("products.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter w = new PrintWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
            w.println("id,sku,name,category,price,stock");
            for (Product p : rows) w.printf("%d,%s,\"%s\",%s,%.2f,%d%n", p.id(), p.sku(), p.name().replace("\"", "\"\""), p.categoryName(), p.price(), p.stock());
            Toast.ok(this, "Exported " + rows.size() + " products");
        } catch (Exception ex) { Toast.err(this, "Export failed: " + ex.getMessage()); }
    }

    private class ProductCell extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            Product p = rows.get(t.convertRowIndexToModel(r));
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 8));
            row.setBackground(s ? t.getSelectionBackground() : Theme.surface);
            JComponent art = new JComponent() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Ui.aa(g);
                    g2.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                    ProductArt.paint(g2, p.categoryIcon(), 0, 0, getWidth(), getHeight(), p.id(), 1.1);
                    g2.dispose();
                }
            };
            art.setPreferredSize(new Dimension(38, 38));
            JPanel wrap = new JPanel(new GridBagLayout()); wrap.setOpaque(false); wrap.add(art);
            row.add(wrap, BorderLayout.WEST);
            JPanel n = new JPanel(new GridLayout(2, 1)); n.setOpaque(false);
            n.add(Ui.label(p.name(), Theme.font(Font.BOLD, 13f), Theme.text));
            String dsc = p.description() == null ? "" : p.description();
            n.add(Ui.label(dsc.length() > 46 ? dsc.substring(0, 46) + "..." : dsc, Theme.small(), Theme.muted));
            row.add(n, BorderLayout.CENTER);
            return row;
        }
    }
}
