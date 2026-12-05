package com.proyojon.shop.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.proyojon.shop.data.Models.User;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;

public class AccountPage extends JPanel {
    public AccountPage(User u) {
        setLayout(new GridBagLayout());
        setOpaque(false);
        JPanel row = Ui.transparent(new GridLayout(1, 2, 20, 0));
        row.setBorder(BorderFactory.createEmptyBorder(10, 32, 28, 32));

        Card profile = new Card(new BorderLayout(0, 14), 24);
        JPanel top = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 16, 0));
        top.add(new Avatar(u.displayName(), 64));
        JPanel n = Ui.transparent(new GridLayout(2, 1));
        n.add(Ui.label(u.displayName(), Theme.font(Font.BOLD, 20f), Theme.text));
        JPanel pw = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 4));
        pw.add(new Pill(u.isAdmin() ? "ADMINISTRATOR" : "CUSTOMER", u.isAdmin() ? Theme.VIOLET : Theme.ACCENT));
        n.add(pw);
        top.add(n);
        profile.add(top, BorderLayout.NORTH);
        JPanel d = Ui.transparent(new GridLayout(0, 1, 0, 12));
        d.add(info("Username", u.username())); d.add(info("Email", u.email() == null ? "-" : u.email()));
        d.add(info("Member since", Ui.date(u.createdAt())));
        profile.add(d, BorderLayout.CENTER);

        Card sec = new Card(new BorderLayout(0, 14), 24);
        sec.add(Ui.label("Change password", Theme.h2(), Theme.text), BorderLayout.NORTH);
        JPasswordField a = pw("Current password"), b = pw("New password (min. 6 characters)"), c = pw("Confirm new password");
        JPanel f = Ui.transparent(new GridLayout(0, 1, 0, 12));
        f.add(a); f.add(b); f.add(c);
        JLabel msg = Ui.label(" ", Theme.small(), Theme.DANGER);
        JPanel bottom = Ui.transparent(new BorderLayout(0, 8));
        Btn save = new Btn("Update password", "lock", Btn.Kind.PRIMARY);
        save.addActionListener(e -> {
            String np = new String(b.getPassword());
            if (np.length() < 6) { msg.setText("New password must be at least 6 characters."); return; }
            if (!np.equals(new String(c.getPassword()))) { msg.setText("Passwords do not match."); return; }
            if (!Repo.Users.changePassword(u.id(), new String(a.getPassword()), np)) { msg.setText("Current password is incorrect."); return; }
            a.setText(""); b.setText(""); c.setText(""); msg.setText(" ");
            Toast.ok(this, "Password updated successfully");
        });
        JPanel bp = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0)); bp.add(save);
        bottom.add(msg, BorderLayout.NORTH); bottom.add(bp, BorderLayout.CENTER);
        sec.add(f, BorderLayout.CENTER); sec.add(bottom, BorderLayout.SOUTH);

        row.add(profile); row.add(sec);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 1; gc.weighty = 1; gc.fill = GridBagConstraints.HORIZONTAL; gc.anchor = GridBagConstraints.NORTH;
        add(row, gc);
    }

    private static JPasswordField pw(String ph) {
        JPasswordField p = new JPasswordField();
        p.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, ph);
        p.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        return p;
    }

    private static JComponent info(String k, String v) {
        JPanel p = Ui.transparent(new GridLayout(2, 1));
        p.add(Ui.label(k.toUpperCase(), Theme.font(Font.BOLD, 11f), Theme.muted));
        p.add(Ui.label(v, Theme.font(Font.PLAIN, 14f), Theme.text));
        return p;
    }
}
