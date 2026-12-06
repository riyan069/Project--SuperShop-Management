package com.proyojon.shop;

import com.proyojon.shop.data.Db;
import com.proyojon.shop.data.Models.User;
import com.proyojon.shop.ui.Anim;
import com.proyojon.shop.ui.FadePane;
import com.proyojon.shop.ui.ProductArt;
import com.proyojon.shop.ui.Theme;
import com.proyojon.shop.view.LoginView;
import com.proyojon.shop.view.Shell;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

/** Window + navigation + theme switching. */
public final class App {
    private App() {}

    public static JFrame frame;
    private static FadePane root;
    private static Supplier<JComponent> current;
    public static User user;

    public static void start() {
        Db.init();
        Theme.apply(true);
        frame = new JFrame("Proyojon SuperShop");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        Image icon = ProductArt.load("/images/shop_logo.png");
        if (icon != null) frame.setIconImage(icon);
        root = new FadePane();
        frame.setContentPane(root);
        frame.setSize(1320, 820);
        frame.setMinimumSize(new Dimension(1180, 720));
        frame.setLocationRelativeTo(null);
        showLogin();
        frame.setVisible(true);
    }

    public static void navigate(Supplier<JComponent> view) {
        current = view;
        root.setBackground(Theme.bg);
        root.show(view.get());
    }

    public static void showLogin() { user = null; Shell.reset(); navigate(LoginView::new); }
    public static void showShell(User u) { user = u; navigate(() -> new Shell(u)); }

    public static void toggleTheme() {
        root.freeze();                       // snapshot the old theme first
        Theme.apply(!Theme.dark);
        SwingUtilities.updateComponentTreeUI(frame);
        root.setBackground(Theme.bg);
        JComponent next;
        Anim.quiet = true;                   // no entrance animations replaying under the cross-fade
        try { next = current.get(); } finally { Anim.quiet = false; }
        root.show(next, false);
    }
}
