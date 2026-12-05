package com.proyojon.shop.view;

import com.proyojon.shop.App;
import com.proyojon.shop.data.Models.User;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Sidebar + top bar + switchable page area, shared by the admin and customer experiences. */
public class Shell extends JPanel {
    private record Nav(String key, String label, String icon, String subtitle, Supplier<JComponent> page) {}

    private static String lastKey;
    public static void reset() { lastKey = null; }

    private final User user;
    private final List<Nav> navs = new ArrayList<>();
    private final List<NavButton> buttons = new ArrayList<>();
    private final FadePane content = new FadePane();
    private final JLabel title = Ui.label("", Theme.font(Font.BOLD, 22f), Theme.text);
    private final JLabel subtitle = Ui.label("", Theme.body(), Theme.muted);
    private CartBadge badge;

    public Shell(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Theme.bg);

        if (user.isAdmin()) {
            navs.add(new Nav("dash", "Dashboard", "dashboard", "Business overview at a glance", () -> new AdminDashboardPage()));
            navs.add(new Nav("products", "Products", "box", "Manage your catalogue and stock levels", () -> new AdminProductsPage()));
            navs.add(new Nav("orders", "Orders", "receipt", "Track and fulfil customer orders", () -> new AdminOrdersPage()));
            navs.add(new Nav("customers", "Customers", "users", "Everyone who shops with you", () -> new AdminCustomersPage()));
        } else {
            navs.add(new Nav("shop", "Shop", "shop", "Fresh picks from every aisle", () -> new ShopPage(user, this::refreshCart)));
            navs.add(new Nav("myorders", "My Orders", "receipt", "Your purchase history and delivery status", () -> new MyOrdersPage(user)));
        }
        navs.add(new Nav("account", "Account", "user", "Profile and security", () -> new AccountPage(user)));

        add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.add(buildTopBar(), BorderLayout.NORTH);
        content.setOpaque(false);
        content.setBackground(Theme.bg);
        main.add(content, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);

        String start = navs.stream().anyMatch(n -> n.key.equals(lastKey)) ? lastKey : navs.get(0).key;
        go(start, false);
        refreshCart();
    }

    private void go(String key, boolean animate) {
        lastKey = key;
        for (int i = 0; i < navs.size(); i++) buttons.get(i).setActive(navs.get(i).key.equals(key));
        Nav n = navs.stream().filter(x -> x.key.equals(key)).findFirst().orElseThrow();
        title.setText(n.label);
        subtitle.setText(n.subtitle);
        JComponent page = n.page.get();
        page.setOpaque(false);
        content.show(page);
    }

    public void refreshCart() {
        if (badge != null) badge.setCount(Repo.Cart.count(user.id()));
    }

    // ---------------------------------------------------------------- sidebar
    private JComponent buildSidebar() {
        JPanel side = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.surface); g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.border); g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(248, 0));
        side.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));

        JPanel brand = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        var logo = ProductArt.load("/images/logo_image.png");
        if (logo != null) {
            JLabel tile = new JLabel(new ImageIcon(logo.getScaledInstance(30, 30, Image.SCALE_SMOOTH))) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Ui.aa(g);
                    g2.setPaint(new GradientPaint(0, 0, new Color(0x059669), getWidth(), getHeight(), new Color(0x1D4ED8)));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            tile.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            brand.add(tile);
        }
        JPanel names = Ui.transparent(new GridLayout(2, 1));
        names.add(Ui.label("Proyojon", Theme.font(Font.BOLD, 17f), Theme.text));
        names.add(Ui.label(user.isAdmin() ? "Admin Console" : "SuperShop", Theme.small(), Theme.muted));
        brand.add(names);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        side.add(brand);
        side.add(Box.createVerticalStrut(30));
        JLabel menu = Ui.label("MENU", Theme.font(Font.BOLD, 11f), Theme.muted);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 0));
        menu.setAlignmentX(LEFT_ALIGNMENT);
        side.add(menu);

        for (Nav n : navs) {
            NavButton b = new NavButton(n.label, n.icon);
            b.addActionListener(e -> go(n.key, true));
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            buttons.add(b);
            side.add(b); side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());

        Card me = new Card(new BorderLayout(10, 0), 10, 16);
        me.add(new Avatar(user.displayName(), 38), BorderLayout.WEST);
        JPanel info = Ui.transparent(new GridLayout(2, 1));
        info.add(Ui.label(user.displayName(), Theme.font(Font.BOLD, 13f), Theme.text));
        info.add(Ui.label(user.isAdmin() ? "Administrator" : "Customer", Theme.small(), Theme.muted));
        me.add(info, BorderLayout.CENTER);
        me.setAlignmentX(LEFT_ALIGNMENT);
        me.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        side.add(me);
        side.add(Box.createVerticalStrut(10));
        Btn out = new Btn("Sign out", "logout", Btn.Kind.SECONDARY);
        out.addActionListener(e -> App.showLogin());
        out.setAlignmentX(LEFT_ALIGNMENT);
        out.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        side.add(out);
        return side;
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(22, 32, 6, 32));
        JPanel t = Ui.transparent(new GridLayout(2, 1, 0, 2));
        t.add(title); t.add(subtitle);
        bar.add(t, BorderLayout.WEST);
        JPanel tools = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Btn theme = Btn.icon(Theme.dark ? "sun" : "moon", Theme.dark ? "Light mode" : "Dark mode");
        theme.addActionListener(e -> App.toggleTheme());
        tools.add(theme);
        if (!user.isAdmin()) {
            badge = new CartBadge();
            badge.addActionListener(e -> CartDrawer.open(this, user, this::refreshCart, () -> go("myorders", true)));
            tools.add(badge);
        }
        bar.add(tools, BorderLayout.EAST);
        return bar;
    }

    // ---------------------------------------------------------------- widgets
    private static class NavButton extends JButton {
        private boolean active;
        private double hover;
        private Timer tm;
        private final String icon;

        NavButton(String text, String icon) {
            super(text);
            this.icon = icon;
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
            setFont(Theme.font(Font.BOLD, 13.5f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { tween(1); }
                @Override public void mouseExited(MouseEvent e) { tween(0); }
            });
        }
        void tween(double to) { if (tm != null) tm.stop(); double from = hover; tm = Anim.run(150, t -> { hover = from + (to - from) * t; repaint(); }); }
        void setActive(boolean a) { active = a; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            if (active) {
                g2.setColor(Ui.alpha(Theme.ACCENT, Theme.dark ? 36 : 28)); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Theme.ACCENT); g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            } else if (hover > 0) {
                g2.setColor(Ui.alpha(Theme.muted, (int) (hover * 30))); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            Color c = active ? Theme.ACCENT : Ui.lerp(Theme.muted, Theme.text, hover);
            setForeground(c);
            setIcon(Icons.of(icon, 19, c));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class CartBadge extends Btn {
        private int count;
        private double pop;

        CartBadge() {
            super("Cart", "cart", Btn.Kind.SECONDARY);
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 46));
        }

        void setCount(int c) {
            if (c != count) { count = c; Anim.run(420, p -> { pop = Math.sin(p * Math.PI); repaint(); }); }
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (count <= 0) return;
            Graphics2D g2 = Ui.aa(g);
            int d = (int) (22 + pop * 6);
            int x = getWidth() - 14 - d + (int) (pop * 3), y = (getHeight() - d) / 2;
            g2.setColor(Theme.ACCENT); g2.fillOval(x, y, d, d);
            g2.setColor(Color.WHITE); g2.setFont(Theme.font(Font.BOLD, 11f));
            String s = String.valueOf(count);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, x + (d - fm.stringWidth(s)) / 2, y + (d + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
