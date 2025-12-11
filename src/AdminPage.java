import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AdminPage extends JPanel {

    private JButton dashboard, ad_item, mngmnt, settings, logout;
    private Cursor crsr;
    private Font fnt;

    public AdminPage(MainFrame frame) {

        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        crsr = new Cursor(Cursor.HAND_CURSOR);
        fnt = new Font("Segoe UI", Font.PLAIN, 18);

        JLabel title = new JLabel("Admin Control Panel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(190, 255, 230));
        title.setBounds(200, 60, 400, 40);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);

        dashboard = createButton("Dashboard", 150);
        ad_item = createButton("Manage Items", 230);
        mngmnt = createButton("Management", 310);
        settings = createButton("Settings", 390);
        logout = createButton("Logout", 470);

        ad_item.addActionListener(e -> frame.showPage("adminCategories"));
        settings.addActionListener(e -> frame.showPage("changePass"));
        logout.addActionListener(e -> frame.showPage("adminLogin"));

        add(dashboard);
        add(ad_item);
        add(mngmnt);
        add(settings);
        add(logout);

        add(new BackButton(frame, "adminLogin"));
    }

    private JButton createButton(String text, int y) {

        JButton btn = new JButton(text);
        btn.setBounds(260, y, 280, 50);
        btn.setFont(fnt);
        btn.setForeground(Color.WHITE);
        btn.setBackground(text.equals("Logout") ? new Color(200, 60, 60) : new Color(0, 130, 90));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(text.equals("Logout") ? new Color(220, 80, 80) : new Color(0, 160, 120), 2));
        btn.setFocusPainted(false);
        btn.setCursor(crsr);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (text.equals("Logout")) {
                    btn.setBackground(new Color(220, 50, 50));
                    btn.setBorder(BorderFactory.createLineBorder(new Color(255, 51, 0), 3));
                } else {
                    btn.setBackground(new Color(0, 180, 120));
                    btn.setBorder(BorderFactory.createLineBorder(new Color(0, 220, 160), 3));
                }
                btn.setFont(btn.getFont().deriveFont(Font.BOLD, 19f));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (text.equals("Logout")) {
                    btn.setBackground(new Color(200, 60, 60));
                    btn.setBorder(BorderFactory.createLineBorder(new Color(220, 80, 80), 2));
                } else {
                    btn.setBackground(new Color(0, 130, 90));
                    btn.setBorder(BorderFactory.createLineBorder(new Color(0, 160, 120), 2));
                }
                btn.setFont(fnt);
            }
        });

        return btn;
    }
}
