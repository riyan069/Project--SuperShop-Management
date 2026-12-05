package com.proyojon.shop.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.proyojon.shop.App;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Split-screen sign-in / sign-up with an animated brand panel. */
public class LoginView extends JPanel {
    private boolean admin;
    private boolean register;
    private final JPanel formHost = Ui.transparent(new BorderLayout());

    public LoginView() {
        setLayout(new BorderLayout());
        setBackground(Theme.bg);
        add(new BrandPanel(), BorderLayout.WEST);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.bg);
        Btn theme = Btn.icon(Theme.dark ? "sun" : "moon", "Switch theme");
        theme.addActionListener(e -> App.toggleTheme());
        JPanel top = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 16, 14));
        top.add(theme);
        right.add(top, BorderLayout.NORTH);
        formHost.setPreferredSize(new Dimension(400, 560));
        JPanel mid = Ui.transparent(new GridBagLayout());
        mid.add(formHost);
        right.add(mid, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);
        buildForm();
    }

    // ---------------------------------------------------------------- form
    private void buildForm() {
        formHost.removeAll();
        JPanel f = Ui.transparent(null);
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));

        JLabel h = Ui.label(register ? "Create your account" : "Welcome back", Theme.font(Font.BOLD, 28f), Theme.text);
        JLabel sub = Ui.label(register ? "Join Proyojon and start shopping in seconds." : "Sign in to continue to your dashboard.",
                Theme.body(), Theme.muted);
        left(h); left(sub);
        f.add(h); f.add(Box.createVerticalStrut(6)); f.add(sub); f.add(Box.createVerticalStrut(24));

        if (!register) {
            JPanel seg = Ui.transparent(new GridLayout(1, 2, 8, 0));
            Btn cust = new Btn("Customer", "user", admin ? Btn.Kind.SECONDARY : Btn.Kind.PRIMARY);
            Btn adm = new Btn("Admin", "lock", admin ? Btn.Kind.PRIMARY : Btn.Kind.SECONDARY);
            cust.addActionListener(e -> { admin = false; buildForm(); });
            adm.addActionListener(e -> { admin = true; buildForm(); });
            seg.add(cust); seg.add(adm);
            left(seg); f.add(seg); f.add(Box.createVerticalStrut(18));
        }

        JTextField name = field("Full name", "user"), email = field("Email address", "mail");
        JTextField user = field("Username", "user");
        JPasswordField pass = new JPasswordField();
        style(pass, "Password", "lock");
        pass.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        if (register) { f.add(name); f.add(Box.createVerticalStrut(12)); f.add(email); f.add(Box.createVerticalStrut(12)); }
        f.add(user); f.add(Box.createVerticalStrut(12)); f.add(pass); f.add(Box.createVerticalStrut(8));

        JLabel err = Ui.label(" ", Theme.small(), Theme.DANGER);
        left(err); f.add(err); f.add(Box.createVerticalStrut(8));

        Btn go = new Btn(register ? "Create account" : "Sign in", Btn.Kind.PRIMARY);
        go.setAlignmentX(LEFT_ALIGNMENT);
        go.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        go.setPreferredSize(new Dimension(400, 44));
        f.add(go);

        Runnable submit = () -> {
            String u = user.getText().trim(), p = new String(pass.getPassword());
            if (u.isEmpty() || p.isEmpty()) { err.setText("Please enter your username and password."); shake(f); return; }
            if (register) {
                if (name.getText().isBlank()) { err.setText("Please enter your full name."); return; }
                if (!email.getText().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { err.setText("Please enter a valid email address."); return; }
                if (p.length() < 6) { err.setText("Password must be at least 6 characters."); return; }
                String e = Repo.Users.register(u, p, name.getText(), email.getText());
                if (e != null) { err.setText(e); return; }
            }
            var found = Repo.Users.login(u, p, admin && !register);
            if (found.isPresent()) App.showShell(found.get());
            else { err.setText("Invalid " + (admin ? "admin" : "customer") + " credentials."); shake(f); }
        };
        go.addActionListener(e -> submit.run());
        pass.addActionListener(e -> submit.run());
        user.addActionListener(e -> pass.requestFocusInWindow());

        f.add(Box.createVerticalStrut(16));
        JPanel sw = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sw.add(Ui.label(register ? "Already have an account?  " : "New to Proyojon?  ", Theme.body(), Theme.muted));
        Btn toggle = new Btn(register ? "Sign in" : "Create an account", Btn.Kind.GHOST);
        toggle.setForeground(Theme.ACCENT);
        toggle.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        toggle.addActionListener(e -> { register = !register; admin = false; buildForm(); });
        sw.add(toggle);
        left(sw); f.add(sw);

        if (!register) {
            f.add(Box.createVerticalStrut(22));
            Card demo = new Card(new BorderLayout(0, 8), 12, 14);
            JLabel t = Ui.label("DEMO ACCESS  -  click to fill", Theme.font(Font.BOLD, 11f), Theme.muted);
            JPanel row = Ui.transparent(new GridLayout(1, 1));
            row.setPreferredSize(new Dimension(10, 42));
            String du = admin ? "admin" : "demo", dp = admin ? "admin123" : "demo123";
            Btn fill = new Btn(du + "  /  " + dp, "tag", Btn.Kind.SECONDARY);
            fill.addActionListener(e -> { user.setText(du); pass.setText(dp); err.setText(" "); });
            row.add(fill);
            demo.add(t, BorderLayout.NORTH); demo.add(row, BorderLayout.CENTER);
            demo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            left(demo); f.add(demo);
        }
        formHost.add(f);
        formHost.revalidate(); formHost.repaint();
    }

    private static void left(JComponent c) { c.setAlignmentX(LEFT_ALIGNMENT); }

    private JTextField field(String ph, String icon) { JTextField t = new JTextField(); style(t, ph, icon); return t; }

    private void style(JTextField t, String ph, String icon) {
        t.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, ph);
        t.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.of(icon, 16, Theme.muted));
        t.setFont(Theme.font(Font.PLAIN, 14f));
        t.setAlignmentX(LEFT_ALIGNMENT);
        t.setPreferredSize(new Dimension(400, 44));
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
    }

    private static void shake(JComponent c) {
        Point o = c.getLocation();
        Anim.run(380, p -> c.setLocation((int) (o.x + Math.sin(p * Math.PI * 6) * 8 * (1 - p)), o.y), () -> c.setLocation(o));
    }

    // ---------------------------------------------------------------- brand panel
    private static class BrandPanel extends JPanel {
        private final double[][] bubbles = new double[9][5]; // x,y,r,speed,phase
        private Timer timer;
        private final BufferedImage logo = ProductArt.load("/images/logo_image.png");
        private double t;

        BrandPanel() {
            setPreferredSize(new Dimension(560, 0));
            setLayout(null);
            Random r = new Random(7);
            for (double[] b : bubbles) { b[0] = r.nextDouble(); b[1] = r.nextDouble(); b[2] = 40 + r.nextDouble() * 110; b[3] = .02 + r.nextDouble() * .05; b[4] = r.nextDouble() * 6; }
        }

        @Override public void addNotify() { super.addNotify(); timer = new Timer(33, e -> { t += .033; repaint(); }); timer.start(); }
        @Override public void removeNotify() { if (timer != null) timer.stop(); super.removeNotify(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x064E3B), w, h, new Color(0x0B1B3A)));
            g2.fillRect(0, 0, w, h);
            for (double[] b : bubbles) {
                double x = b[0] * w + Math.sin(t * b[3] * 8 + b[4]) * 40, y = ((b[1] - t * b[3] * .08) % 1 + 1) % 1 * (h + 200) - 100;
                g2.setPaint(new RadialGradientPaint((float) x, (float) y, (float) b[2], new float[]{0f, 1f},
                        new Color[]{new Color(52, 211, 153, 70), new Color(52, 211, 153, 0)}));
                g2.fill(new java.awt.geom.Ellipse2D.Double(x - b[2], y - b[2], b[2] * 2, b[2] * 2));
            }
            int x = 56, y = 70;
            if (logo != null) g2.drawImage(logo, x, y, 64, 64, null);
            g2.setColor(Color.WHITE); g2.setFont(Theme.font(Font.BOLD, 22f)); g2.drawString("Proyojon", x + 78, y + 30);
            g2.setColor(new Color(167, 243, 208)); g2.setFont(Theme.font(Font.PLAIN, 13f)); g2.drawString("SuperShop Management Suite", x + 78, y + 50);

            g2.setColor(Color.WHITE); g2.setFont(Theme.font(Font.BOLD, 40f));
            g2.drawString("Run your shop,", x, y + 190); g2.drawString("beautifully.", x, y + 238);
            g2.setColor(new Color(209, 250, 229, 200)); g2.setFont(Theme.font(Font.PLAIN, 15f));
            g2.drawString("Inventory, orders and analytics in one fast", x, y + 280);
            g2.drawString("desktop app - for owners and customers.", x, y + 302);

            String[] feats = {"Live sales dashboard with animated charts", "Atomic checkout with stock protection", "Role-based access, salted password hashing"};
            for (int i = 0; i < feats.length; i++) {
                int fy = y + 360 + i * 38;
                g2.setColor(new Color(16, 185, 129, 70)); g2.fillOval(x, fy - 17, 26, 26);
                Icons.of("check", 14, new Color(110, 231, 183)).paintIcon(this, g2, x + 6, fy - 11);
                g2.setColor(Color.WHITE); g2.setFont(Theme.font(Font.PLAIN, 14f)); g2.drawString(feats[i], x + 40, fy + 2);
            }
            g2.dispose();
        }
    }
}
