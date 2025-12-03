import javax.swing.*;
import java.awt.*;

public class ChangePasswordPage extends JPanel {

    private JLabel old_label, new_label, re_label;
    private JPasswordField old_pass, new_pass, re_pass;
    private JButton save;
    private Font fnt;
    private Cursor crsr;

    public ChangePasswordPage(MainFrame frame) {

        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        fnt = new Font("MV Boli", Font.PLAIN, 18);

        old_label = new JLabel("Enter old pass:");
        old_label.setBounds(200, 150, 200, 100);
        old_label.setFont(fnt);
        old_label.setForeground(Color.WHITE);
        add(old_label);

        old_pass = new JPasswordField();
        old_pass.setBounds(350, 188, 200, 30);
        add(old_pass);

        new_label = new JLabel("Enter new pass:");
        new_label.setBounds(200, 200, 200, 100);
        new_label.setFont(fnt);
        new_label.setForeground(Color.WHITE);
        add(new_label);

        new_pass = new JPasswordField();
        new_pass.setBounds(350, 238, 200, 30);
        add(new_pass);

        re_label = new JLabel("Re-enter new pass:");
        re_label.setBounds(200, 250, 200, 100);
        re_label.setFont(fnt);
        re_label.setForeground(Color.WHITE);
        add(re_label);

        re_pass = new JPasswordField();
        re_pass.setBounds(350, 288, 200, 30);
        add(re_pass);

        crsr = new Cursor(Cursor.HAND_CURSOR);

        save = new JButton("Save");
        save.setBounds(450, 350, 100, 30);
        save.setCursor(crsr);
        add(save);

        save.addActionListener(e -> {
            String oldp = new String(old_pass.getPassword());
            String newp = new String(new_pass.getPassword());
            String rep = new String(re_pass.getPassword());

            if (!oldp.equals("123")) {
                JOptionPane.showMessageDialog(null, "Old password wrong!");
            } else if (!newp.equals(rep)) {
                JOptionPane.showMessageDialog(null, "New passwords do not match!");
            } else {
                JOptionPane.showMessageDialog(null, "Password changed!");
            }

            old_pass.setText("");
            new_pass.setText("");
            re_pass.setText("");
        });

        add(new BackButton(frame, "admin"));
    }
}
