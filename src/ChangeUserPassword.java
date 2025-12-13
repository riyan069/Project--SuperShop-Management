import db.AdminDAO;
import db.UserDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ChangeUserPassword extends JPanel {

    private JPasswordField old_pass, new_pass, re_pass;
    private JButton save;
    private Font fnt;
    private Cursor crsr;

    public ChangeUserPassword(MainFrame frame) {

        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        crsr = new Cursor(Cursor.HAND_CURSOR);
        fnt = new Font("Segoe UI", Font.PLAIN, 18);

        JLabel title = new JLabel("Change Password", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(190, 255, 230));
        title.setBounds(0, 50, 800, 40);
        add(title);

        int lbl_x = 200;
        int field_x = 400;
        int y = 150;
        int gap = 70;
        int fieldWidth = 200;
        int fieldHeight = 35;

        JLabel old_label = createLabel("old", "Enter old password:", lbl_x, y);
        old_pass = createPasswordField(field_x, y, fieldWidth, fieldHeight);

        JLabel new_label = createLabel("new", "Enter new password:", lbl_x, y + gap);
        new_pass = createPasswordField(field_x, y + gap, fieldWidth, fieldHeight);

        JLabel re_label = createLabel("re", "Re-enter new password:", lbl_x, y + gap * 2);
        re_pass = createPasswordField(field_x, y + gap * 2, fieldWidth, fieldHeight);

        save = createButton("Save", 350 + 30);

        save.addActionListener(e -> {
            String oldp = new String(old_pass.getPassword());
            String newp = new String(new_pass.getPassword());
            String rep = new String(re_pass.getPassword());

            if (oldp.isEmpty() || newp.isEmpty() || rep.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Something is error!");
            } else {
                if(UserDAO.checkLogin(UserLogin.CurrentUserName,oldp)){
                    if (newp.equals(rep)) {
                        if(UserDAO.updateLogin(UserLogin.CurrentUserName,oldp, newp))
                        {
                            JOptionPane.showMessageDialog(null, "User password changed successfully");
                        }
                        else{
                            JOptionPane.showMessageDialog(null, "User password did not changed");
                        }
                    }
                }

            }

            old_pass.setText("");
            new_pass.setText("");
            re_pass.setText("");
        });

        add(old_label);
        add(old_pass);
        add(new_label);
        add(new_pass);
        add(re_label);
        add(re_pass);
        add(save);

        add(new BackButton(frame, "admin"));
    }

    private JLabel createLabel(String srt, String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        if (srt.equals("re")) {
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        } else {
            lbl.setFont(fnt);
        }

        lbl.setForeground(Color.WHITE);
        lbl.setBounds(x, y, 200, 30);
        return lbl;
    }

    private JPasswordField createPasswordField(int x, int y, int width, int height) {
        JPasswordField pf = new JPasswordField();
        pf.setBounds(x, y, width, height);
        pf.setFont(fnt);
        pf.setBackground(new Color(30, 40, 40));
        pf.setForeground(Color.WHITE);
        pf.setBorder(BorderFactory.createLineBorder(new Color(0, 160, 120), 2));
        pf.setCaretColor(Color.WHITE);
        return pf;
    }

    private JButton createButton(String text, int y) {
        JButton btn = new JButton(text);
        btn.setBounds(300, y, 200, 45);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(0, 130, 90));
        btn.setBorder(BorderFactory.createLineBorder(new Color(0, 160, 120), 2));
        btn.setOpaque(true);
        btn.setCursor(crsr);
        btn.setFocusPainted(false);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(0, 180, 120));
                btn.setBorder(BorderFactory.createLineBorder(new Color(0, 220, 160), 3));
                btn.setFont(btn.getFont().deriveFont(Font.BOLD, 19f));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(0, 130, 90));
                btn.setBorder(BorderFactory.createLineBorder(new Color(0, 160, 120), 2));
                btn.setFont(fnt);
            }
        });

        return btn;
    }
}
