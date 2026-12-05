package com.proyojon.shop.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.proyojon.shop.data.Models.*;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Customer storefront: hero banner, search, category filter, sortable product grid. */
public class ShopPage extends JPanel {
    private final User user;
    private final Runnable onCartChanged;
    private int category = 0;
    private String sort = "name";
    private final JTextField search = new JTextField();
    private final ResponsiveGrid grid = new ResponsiveGrid(215, 262, 18);
    private final JLabel count = Ui.label("", Theme.body(), Theme.muted);
    private final Timer debounce;

    public ShopPage(User user, Runnable onCartChanged) {
        this.user = user; this.onCartChanged = onCartChanged;
        setLayout(new BorderLayout());
        setOpaque(false);

        VPanel col = new VPanel();
        col.setBorder(BorderFactory.createEmptyBorder(8, 32, 28, 32));
        col.add(new Hero());
        col.add(Box.createVerticalStrut(18));

        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search products or SKU...");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of("search", 16, Theme.muted));
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        search.setPreferredSize(new Dimension(340, 42));
        debounce = new Timer(220, e -> load());
        debounce.setRepeats(false);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { debounce.restart(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { debounce.restart(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { debounce.restart(); }
        });

        JComboBox<String> sortBox = new JComboBox<>(new String[]{"Name A-Z", "Price: low to high", "Price: high to low", "Lowest stock"});
        sortBox.addActionListener(e -> {
            sort = new String[]{"name", "price_asc", "price_desc", "stock"}[sortBox.getSelectedIndex()];
            load();
        });
        JPanel tools = Ui.transparent(new BorderLayout(12, 0));
        tools.add(search, BorderLayout.WEST);
        JPanel r = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        r.add(count); r.add(sortBox);
        tools.add(r, BorderLayout.CENTER);
        tools.setAlignmentX(LEFT_ALIGNMENT);
        tools.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        col.add(tools);
        col.add(Box.createVerticalStrut(14));

        JPanel chips = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setAlignmentX(LEFT_ALIGNMENT);
        List<Category> cats = Repo.Catalog.categories();
        ButtonGroup bg = new ButtonGroup();
        chips.add(chip("All", 0, Theme.ACCENT, bg, true));
        for (Category c : cats) chips.add(chip(c.name(), c.id(), ProductArt.tint(c.icon()), bg, false));
        JScrollPane chipScroll = new JScrollPane(chips, ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        chipScroll.setBorder(null); chipScroll.setOpaque(false); chipScroll.getViewport().setOpaque(false);
        chipScroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 6));
        chipScroll.setAlignmentX(LEFT_ALIGNMENT);
        chipScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        col.add(chipScroll);
        col.add(Box.createVerticalStrut(14));

        grid.setAlignmentX(LEFT_ALIGNMENT);
        col.add(grid);
        add(VPanel.scroll(col), BorderLayout.CENTER);
        load();
    }

    private JToggleButton chip(String text, int id, Color tint, ButtonGroup bg, boolean selected) {
        JToggleButton b = new JToggleButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                boolean on = isSelected();
                g2.setColor(on ? tint : Theme.surface);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 4, getHeight(), getHeight());
                g2.setColor(on ? tint : Theme.border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 5, getHeight(), getHeight());
                if (!on) { g2.setColor(tint); g2.fillOval(12, (getHeight() - 4) / 2 - 3, 7, 7); }
                g2.dispose();
                setForeground(on ? Color.WHITE : Theme.text);
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.font(Font.BOLD, 12.5f));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, selected ? 18 : 26, 12, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setSelected(selected);
        bg.add(b);
        b.addActionListener(e -> { category = id; load(); });
        return b;
    }

    private void load() {
        List<Product> items = Repo.Catalog.search(category, search.getText(), sort);
        grid.removeAll();
        if (items.isEmpty()) {
            JPanel empty = Ui.transparent(new GridBagLayout());
            JPanel in = Ui.transparent(new GridLayout(0, 1, 0, 6));
            in.add(new JLabel(Icons.of("search", 40, Theme.muted), SwingConstants.CENTER));
            JLabel l = Ui.label("No products match your search", Theme.h2(), Theme.text); l.setHorizontalAlignment(SwingConstants.CENTER);
            in.add(l);
            empty.add(in);
            grid.setLayout(new BorderLayout());
            grid.add(empty);
            grid.setPreferredSize(new Dimension(10, 220));
        } else {
            ResponsiveGrid fresh = new ResponsiveGrid(215, 262, 18);
            grid.setLayout(fresh.getLayout());
            grid.setPreferredSize(null);
            for (Product p : items) grid.add(new ProductCard(p, this::add));
        }
        count.setText(items.size() + " products");
        grid.revalidate(); grid.repaint();
    }

    private void add(Product p) {
        if (Repo.Cart.add(user.id(), p.id(), 1)) { Toast.ok(this, p.name() + " added to cart"); }
        else Toast.err(this, "No more stock available for " + p.name());
        onCartChanged.run();
    }

    // ---------------------------------------------------------------- hero
    private static class Hero extends JComponent {
        private Timer timer;
        private double t;

        Hero() { setPreferredSize(new Dimension(10, 150)); setMaximumSize(new Dimension(Integer.MAX_VALUE, 150)); setAlignmentX(LEFT_ALIGNMENT); }
        @Override public void addNotify() { super.addNotify(); timer = new Timer(33, e -> { t += .012; repaint(); }); timer.start(); }
        @Override public void removeNotify() { if (timer != null) timer.stop(); super.removeNotify(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            int w = getWidth(), h = getHeight();
            var clip = new java.awt.geom.RoundRectangle2D.Double(0, 0, w, h, 24, 24);
            g2.clip(clip);
            g2.setPaint(new GradientPaint(0, 0, new Color(0x059669), w, h, new Color(0x1D4ED8)));
            g2.fill(clip);
            double sx = ((t % 1.6) - .3) * w * 1.4;
            g2.setPaint(new GradientPaint((float) sx, 0, new Color(255, 255, 255, 0), (float) (sx + 160), 60, new Color(255, 255, 255, 38)));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new GradientPaint((float) (sx + 160), 60, new Color(255, 255, 255, 38), (float) (sx + 320), 120, new Color(255, 255, 255, 0)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 255, 255, 28));
            g2.fillOval(w - 260, -90, 300, 300);
            g2.fillOval(w - 120, 60, 180, 180);
            String[] icons = {"food_icon", "sports_icon", "toy_icon", "grocery_icon"};
            for (int i = 0; i < icons.length; i++) {
                var img = ProductArt.icon(icons[i]);
                if (img == null) continue;
                int s = 74 - i * 6;
                int x = w - 120 - i * 92, y = (int) (34 + Math.sin(t * 4 + i * 1.6) * 8 + (i % 2) * 12);
                double sc = Math.min(s / (double) img.getWidth(), s / (double) img.getHeight());
                g2.drawImage(img, x, y, (int) (img.getWidth() * sc), (int) (img.getHeight() * sc), null);
            }
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 28f)); g2.drawString("Fresh deals, delivered fast", 32, 62);
            g2.setColor(new Color(255, 255, 255, 220)); g2.setFont(Theme.font(Font.PLAIN, 14.5f));
            g2.drawString("Free delivery on orders over $50  -  7 aisles  -  one-tap checkout", 32, 92);
            g2.setColor(new Color(255, 255, 255, 50)); g2.fillRoundRect(32, 108, 232, 26, 26, 26);
            g2.setColor(Color.WHITE); g2.setFont(Theme.font(Font.BOLD, 12f)); g2.drawString("Use code PROYOJON10 for 10% off", 46, 125);
            g2.dispose();
        }
    }
}
