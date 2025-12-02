import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPage extends JPanel {

    private JLabel user_label, pass_label;
    private JTextField user_tf;
    private JPasswordField pass_tf;
    private JButton sbmt, clr, sign;
    private Font fnt;
    private Cursor crsr;

    public LoginPage(MainFrame frame) {

        setLayout(null);
        setBackground(Color.BLACK);

        fnt = new Font("MV Boli", Font.PLAIN, 20);

        user_label = new JLabel("user");
        user_label.setBounds(250, 150, 100, 100);
        user_label.setFont(fnt);
        user_label.setForeground(Color.WHITE);
        add(user_label);

        user_tf = new JTextField();
        user_tf.setFont(fnt);
        user_tf.setBounds(300, 188, 200, 30);
        add(user_tf);

        pass_label = new JLabel("pass");
        pass_label.setBounds(250, 200, 100, 100);
        pass_label.setFont(fnt);
        pass_label.setForeground(Color.WHITE);
        add(pass_label);

        pass_tf = new JPasswordField();
        pass_tf.setFont(fnt);
        pass_tf.setBounds(300, 238, 200, 30);
        pass_tf.setEchoChar('*');
        add(pass_tf);

        crsr = new Cursor(Cursor.HAND_CURSOR);

        clr = new JButton("Clear");
        clr.setBounds(518, 240, 65, 20);
        clr.setCursor(crsr);
        add(clr);

        sbmt = new JButton("Login");
        sbmt.setBounds(270, 300, 100, 30);
        sbmt.setCursor(crsr);
        add(sbmt);

        sign = new JButton("Sign up");
        sign.setBounds(400, 300, 100, 30);
        sign.setCursor(crsr);
        add(sign);

        clr.addActionListener(ae -> {
            user_tf.setText("");
            pass_tf.setText("");
        });

        sbmt.addActionListener(ae -> {
            String s1 = user_tf.getText();
            String s2 = new String(pass_tf.getPassword());

            if (s1.isEmpty() || s2.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Something is error!");
            }
            else if (s1.equals("admin") && s2.equals("123")) {
                JOptionPane.showMessageDialog(null, "Logged in as Admin");
                frame.showPage("admin");
            }
            else if (s1.equals("admin")) {
                JOptionPane.showMessageDialog(null, "Wrong password!");
            }
            else {
                JOptionPane.showMessageDialog(null, "Logged in");
                frame.showPage("user");
            }
        });

        sign.addActionListener(ae -> {
            String s1 = user_tf.getText();
            String s2 = new String(pass_tf.getPassword());

            if (s1.isEmpty() || s2.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Something is error!");
            }
            else if (s1.equals("admin") && s2.equals("123")) {
                JOptionPane.showMessageDialog(null, "Please Login");

                user_tf.setText(null);
                pass_tf.setText(null);
            }
            else if (s1.equals("admin")) {
                JOptionPane.showMessageDialog(null, "Wrong password!");
                user_tf.setText(null);
                pass_tf.setText(null);
            }
            else {
                JOptionPane.showMessageDialog(null, "Created an account");
                user_tf.setText(null);
                pass_tf.setText(null);
            }
        });
    }
}
