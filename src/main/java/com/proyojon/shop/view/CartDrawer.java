package com.proyojon.shop.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.proyojon.shop.data.Models.*;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/** Slide-in shopping cart with live totals, coupon, payment choice and an atomic checkout. */
public final class CartDrawer extends JPanel {
    static final double FREE_DELIVERY_FROM = 50, DELIVERY = 4.99, TAX = 0.05, COUPON_RATE = 0.10;
    private static final int WIDTH = 440;

    private final User user;
    private final Runnable onChange, onViewOrders;
    private final JLayeredPane layer;
    private final JPanel scrim;
    private boolean coupon;
    private String payment = "Card";
    private final JPanel host = new JPanel(new BorderLayout());

    public static void open(Component anchor, User user, Runnable onChange, Runnable onViewOrders) {
        JRootPane root = SwingUtilities.getRootPane(anchor);
        if (root == null) return;
        JLayeredPane lp = root.getLayeredPane();
        CartDrawer d = new CartDrawer(user, onChange, onViewOrders, lp);
        d.scrim.setBounds(0, 0, lp.getWidth(), lp.getHeight());
        lp.add(d.scrim, JLayeredPane.PALETTE_LAYER);
        d.setBounds(lp.getWidth(), 0, WIDTH, lp.getHeight());
        lp.add(d, Integer.valueOf(JLayeredPane.PALETTE_LAYER + 1));
        d.render();
        d.validate();
        Anim.run(340, p -> { d.setLocation((int) (lp.getWidth() - WIDTH * p), 0); d.scrim.repaint(); });
        d.alpha = 0; Anim.run(340, p -> { d.alpha = p; d.scrim.repaint(); });
    }

    private double alpha;

    private CartDrawer(User user, Runnable onChange, Runnable onViewOrders, JLayeredPane layer) {
        super(new BorderLayout());
        this.user = user; this.onChange = onChange; this.onViewOrders = onViewOrders; this.layer = layer;
        setBackground(Theme.surface);
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.border));
        host.setOpaque(false);
        add(host);
        scrim = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, (int) (alpha * 130))); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        scrim.setOpaque(false);
        scrim.addMouseListener(new MouseAdapter() { @Override public void mousePressed(MouseEvent e) { close(); } });
        layer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                scrim.setSize(layer.getSize());
                setBounds(layer.getWidth() - WIDTH, 0, WIDTH, layer.getHeight());
            }
        });
    }

    private void close() {
        Anim.run(260, p -> { setLocation((int) (layer.getWidth() - WIDTH * (1 - p)), 0); alpha = 1 - p; scrim.repaint(); }, () -> {
            layer.remove(this); layer.remove(scrim); layer.repaint();
        });
        onChange.run();
    }

    // ---------------------------------------------------------------- main view
    private void render() {
        host.removeAll();
        List<CartLine> lines = Repo.Cart.lines(user.id());
        double sub = lines.stream().mapToDouble(CartLine::total).sum();
        double discount = coupon ? sub * COUPON_RATE : 0;
        double delivery = lines.isEmpty() || sub >= FREE_DELIVERY_FROM ? 0 : DELIVERY;
        double tax = (sub - discount) * TAX;
        double total = sub - discount + delivery + tax;

        JPanel head = Ui.transparent(new BorderLayout());
        head.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 16));
        head.add(Ui.label("Your cart", Theme.font(Font.BOLD, 20f), Theme.text), BorderLayout.WEST);
        Btn x = Btn.icon("x", "Close");
        x.addActionListener(e -> close());
        head.add(x, BorderLayout.EAST);
        host.add(head, BorderLayout.NORTH);

        if (lines.isEmpty()) {
            JPanel empty = Ui.transparent(new GridBagLayout());
            JPanel in = Ui.transparent(new GridLayout(0, 1, 0, 8));
            in.add(new JLabel(Icons.of("cart", 54, Theme.muted), SwingConstants.CENTER));
            JLabel a = Ui.label("Your cart is empty", Theme.h2(), Theme.text); a.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel b = Ui.label("Add something delicious from the shop.", Theme.body(), Theme.muted); b.setHorizontalAlignment(SwingConstants.CENTER);
            in.add(a); in.add(b);
            Btn go = new Btn("Continue shopping", Btn.Kind.PRIMARY);
            go.addActionListener(e -> close());
            JPanel gp = Ui.transparent(new FlowLayout(FlowLayout.CENTER)); gp.add(go);
            in.add(gp);
            empty.add(in);
            host.add(empty, BorderLayout.CENTER);
            relayout();
            return;
        }

        VPanel list = new VPanel();
        list.setBorder(BorderFactory.createEmptyBorder(0, 24, 8, 16));
        list.add(deliveryBar(sub));
        list.add(Box.createVerticalStrut(10));
        for (CartLine l : lines) { list.add(row(l)); list.add(Box.createVerticalStrut(8)); }
        host.add(VPanel.scroll(list), BorderLayout.CENTER);

        JPanel foot = Ui.transparent(null);
        foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));
        foot.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.border),
                BorderFactory.createEmptyBorder(14, 24, 20, 24)));

        JTextField code = new JTextField(coupon ? "PROYOJON10" : "");
        code.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Coupon code");
        code.setEnabled(!coupon);
        Btn apply = new Btn(coupon ? "Applied" : "Apply", Btn.Kind.SECONDARY);
        apply.setEnabled(!coupon);
        apply.addActionListener(e -> {
            if (code.getText().trim().equalsIgnoreCase("PROYOJON10")) { coupon = true; Toast.ok(this, "Coupon applied: 10% off"); render(); }
            else Toast.err(this, "That coupon code isn't valid");
        });
        JPanel cp = Ui.transparent(new BorderLayout(8, 0));
        cp.add(code, BorderLayout.CENTER); cp.add(apply, BorderLayout.EAST);
        fadd(foot, cp);

        JComboBox<String> pay = new JComboBox<>(new String[]{"Card", "Cash on Delivery", "Mobile Wallet"});
        pay.setSelectedItem(payment);
        pay.addActionListener(e -> payment = (String) pay.getSelectedItem());
        JPanel pp = Ui.transparent(new BorderLayout(8, 0));
        pp.add(Ui.label("Payment", Theme.body(), Theme.muted), BorderLayout.WEST); pp.add(pay, BorderLayout.CENTER);
        fadd(foot, pp);

        fadd(foot, sum("Subtotal", Ui.money(sub), Theme.text));
        if (coupon) foot.add(sum("Coupon (10%)", "-" + Ui.money(discount), Theme.ACCENT));
        fadd(foot, sum("Delivery", delivery == 0 ? "Free" : Ui.money(delivery), delivery == 0 ? Theme.ACCENT : Theme.text));
        fadd(foot, sum("Tax (5%)", Ui.money(tax), Theme.text));
        JPanel tot = Ui.transparent(new BorderLayout());
        tot.add(Ui.label("Total", Theme.font(Font.BOLD, 16f), Theme.text), BorderLayout.WEST);
        tot.add(Ui.label(Ui.money(total), Theme.font(Font.BOLD, 20f), Theme.text), BorderLayout.EAST);
        fadd(foot, tot);

        Btn place = new Btn("Place order  -  " + Ui.money(total), "check", Btn.Kind.PRIMARY);
        place.setPreferredSize(new Dimension(10, 46));
        place.addActionListener(e -> {
            try {
                int id = Repo.Orders.checkout(user.id(), payment, Math.round(total * 100) / 100.0);
                onChange.run();
                success(id, lines, total);
                Confetti.burst(this);
            } catch (IllegalStateException ex) {
                Toast.err(this, ex.getMessage());
                render();
            }
        });
        fadd(foot, place);
        host.add(foot, BorderLayout.SOUTH);
        relayout();
    }

    private static void fadd(JPanel p, JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(c.getPreferredSize().height, 22)));
        p.add(c); p.add(Box.createVerticalStrut(8));
    }

    private void relayout() { host.revalidate(); host.repaint(); }

    private static JComponent sum(String k, String v, Color c) {
        JPanel p = Ui.transparent(new BorderLayout());
        p.add(Ui.label(k, Theme.body(), Theme.muted), BorderLayout.WEST);
        p.add(Ui.label(v, Theme.font(Font.BOLD, 13.5f), c), BorderLayout.EAST);
        return p;
    }

    private JComponent deliveryBar(double sub) {
        double left = Math.max(0, FREE_DELIVERY_FROM - sub);
        JPanel p = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Ui.alpha(Theme.ACCENT, 22)); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                int bw = getWidth() - 28, by = getHeight() - 18;
                g2.setColor(Ui.alpha(Theme.muted, 50)); g2.fillRoundRect(14, by, bw, 6, 6, 6);
                g2.setColor(Theme.ACCENT); g2.fillRoundRect(14, by, (int) (bw * Math.min(1, sub / FREE_DELIVERY_FROM)), 6, 6, 6);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 14, 22, 14));
        p.add(Ui.label(left == 0 ? "You've unlocked free delivery!" : "Add " + Ui.money(left) + " more for free delivery",
                Theme.font(Font.BOLD, 12.5f), Theme.ACCENT), BorderLayout.CENTER);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        return p;
    }

    private JComponent row(CartLine l) {
        Product p = l.product();
        JPanel r = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Theme.surface2); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        r.setOpaque(false);
        r.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 12));
        JComponent art = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                ProductArt.paint(g2, p.categoryIcon(), 0, 0, getWidth(), getHeight(), p.id(), 1.1);
                g2.dispose();
            }
        };
        art.setPreferredSize(new Dimension(58, 58));
        r.add(art, BorderLayout.WEST);

        JPanel mid = Ui.transparent(new GridLayout(2, 1, 0, 2));
        JLabel n = Ui.label(p.name(), Theme.font(Font.BOLD, 13f), Theme.text);
        mid.add(n);
        mid.add(Ui.label(Ui.money(p.price()) + " each", Theme.small(), Theme.muted));
        JPanel midWrap = Ui.transparent(new BorderLayout(0, 6));
        midWrap.add(mid, BorderLayout.NORTH);
        JPanel step = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 6, 0));
        Btn minus = Btn.icon("minus", "Less"), plus = Btn.icon("plus", "More");
        minus.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6)); plus.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        minus.withIconSize(13); plus.withIconSize(13);
        minus.addActionListener(e -> { Repo.Cart.setQty(user.id(), p.id(), l.qty() - 1); onChange.run(); render(); });
        plus.addActionListener(e -> {
            if (l.qty() >= p.stock()) { Toast.err(this, "Only " + p.stock() + " in stock"); return; }
            Repo.Cart.setQty(user.id(), p.id(), l.qty() + 1); onChange.run(); render();
        });
        step.add(minus);
        step.add(Ui.label(String.valueOf(l.qty()), Theme.font(Font.BOLD, 13f), Theme.text));
        step.add(plus);
        midWrap.add(step, BorderLayout.CENTER);
        r.add(midWrap, BorderLayout.CENTER);

        JPanel right = Ui.transparent(new BorderLayout());
        right.add(Ui.label(Ui.money(l.total()), Theme.font(Font.BOLD, 14f), Theme.text), BorderLayout.NORTH);
        Btn del = Btn.icon("trash", "Remove");
        del.withIconSize(15);
        del.addActionListener(e -> { Repo.Cart.setQty(user.id(), p.id(), 0); onChange.run(); render(); });
        JPanel dp = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 0, 0)); dp.add(del);
        right.add(dp, BorderLayout.SOUTH);
        r.add(right, BorderLayout.EAST);
        r.setAlignmentX(LEFT_ALIGNMENT);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        r.setPreferredSize(new Dimension(10, 92));
        return r;
    }

    // ---------------------------------------------------------------- success state
    private void success(int orderId, List<CartLine> lines, double total) {
        host.removeAll();
        JPanel c = Ui.transparent(new GridBagLayout());
        JPanel in = Ui.transparent(new GridLayout(0, 1, 0, 10));
        JComponent tick = new JComponent() {
            double p;
            { setPreferredSize(new Dimension(84, 84)); Anim.run(700, v -> { p = v; repaint(); }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Ui.alpha(Theme.ACCENT, 40)); g2.fillOval(0, 0, 84, 84);
                g2.setColor(Theme.ACCENT); g2.fillOval((int) (42 - 30 * p), (int) (42 - 30 * p), (int) (60 * p), (int) (60 * p));
                g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double q = Math.max(0, (p - .4) / .6);
                Path2Dhelper.tick(g2, q);
                g2.dispose();
            }
        };
        JPanel tp = Ui.transparent(new FlowLayout(FlowLayout.CENTER)); tp.add(tick);
        in.add(tp);
        JLabel a = Ui.label("Order placed!", Theme.font(Font.BOLD, 24f), Theme.text); a.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel b = Ui.label("Order #" + (1000 + orderId) + "  -  " + Ui.money(Math.round(total * 100) / 100.0), Theme.font(Font.BOLD, 14f), Theme.ACCENT);
        b.setHorizontalAlignment(SwingConstants.CENTER);
        int items = lines.stream().mapToInt(CartLine::qty).sum();
        JLabel d = Ui.label(items + " items  -  paid by " + payment + "  -  status: Processing", Theme.body(), Theme.muted);
        d.setHorizontalAlignment(SwingConstants.CENTER);
        in.add(a); in.add(b); in.add(d);
        Btn track = new Btn("Track my order", "receipt", Btn.Kind.PRIMARY);
        track.addActionListener(e -> { close(); onViewOrders.run(); });
        Btn more = new Btn("Keep shopping", Btn.Kind.SECONDARY);
        more.addActionListener(e -> close());
        JPanel bp = Ui.transparent(new FlowLayout(FlowLayout.CENTER, 10, 14)); bp.add(more); bp.add(track);
        in.add(bp);
        c.add(in);
        host.add(c);
        relayout();
    }

    /** Draws an animated check mark inside the success badge. */
    private static final class Path2Dhelper {
        static void tick(Graphics2D g, double q) {
            if (q <= 0) return;
            double[][] pts = {{28, 44}, {38, 54}, {58, 32}};
            double len1 = Math.hypot(10, 10), len2 = Math.hypot(20, 22), tot = len1 + len2, d = tot * q;
            java.awt.geom.Path2D.Double p = new java.awt.geom.Path2D.Double();
            p.moveTo(pts[0][0], pts[0][1]);
            if (d <= len1) p.lineTo(pts[0][0] + 10 * d / len1, pts[0][1] + 10 * d / len1);
            else { p.lineTo(pts[1][0], pts[1][1]); double r = (d - len1) / len2; p.lineTo(pts[1][0] + 20 * r, pts[1][1] - 22 * r); }
            g.draw(p);
        }
    }
}
