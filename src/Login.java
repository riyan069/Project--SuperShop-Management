import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Login extends JFrame {
    private JFrame login;
    private JLabel user_label, pass_label;
    private JTextField user_tf;
    private  JPasswordField pass_tf;
    private JButton sbmt, clr,sign;
    private Font fnt;
    private Container c;
    private Cursor crsr;

    public void login_body() {
        fnt = new Font("MV Boli", Font.PLAIN, 20);

        user_label = new JLabel("user  ");
        user_label.setBounds(250, 150, 100, 100);
        user_label.setFont(fnt);
        user_label.setForeground(Color.WHITE);
        c.add(user_label);

        user_tf = new JTextField();
        user_tf.setFont(fnt);
        user_tf.setBounds(300, 188, 200, 30);
        c.add(user_tf);

        pass_label = new JLabel("pass  ");
        pass_label.setBounds(250, 200, 100, 100);
        pass_label.setFont(fnt);
        pass_label.setForeground(Color.WHITE);
        c.add(pass_label);

        pass_tf = new JPasswordField();
        pass_tf.setFont(fnt);
        pass_tf.setBounds(300, 238, 200, 30);
        pass_tf.setEchoChar('*');
        c.add(pass_tf);

        crsr = new Cursor(Cursor.HAND_CURSOR);

        clr = new JButton("Clear");
        clr.setBounds(518, 240, 65, 20);
        clr.setCursor(crsr);
        c.add(clr);

        sbmt = new JButton("Login");
        sbmt.setBounds(270, 300, 100, 30);
        sbmt.setCursor(crsr);
        c.add(sbmt);

        sign = new JButton("Sign up");
        sign.setBounds(400, 300, 100, 30);
        sign.setCursor(crsr);
        c.add(sign);

        clr.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                user_tf.setText(null);
                pass_tf.setText(null);
            }
        });

        sbmt.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {

                String s1 = user_tf.getText();
                String s2 = pass_tf.getText();
                if (s1.isEmpty() || s2.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Something is error!");
                    user_tf.setText(null);
                    pass_tf.setText(null);
                }
                else if(s1.equals("admin") && s2.equals("123")){
                    JOptionPane.showMessageDialog(null, "Logged in as a Admin");
                    dispose();
                    new Admin(Login.this);
                }
                else if(s1.equals("admin") && !s2.equals("123")){
                    JOptionPane.showMessageDialog(null, "Wrong user or password");
                    user_tf.setText(null);
                    pass_tf.setText(null);
                }
                else {
                    JOptionPane.showMessageDialog(null, "Logged in");
                    dispose();
                    new User(Login.this);
                }
            }
        });

        sign.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {

                String s1 = user_tf.getText();
                String s2 = pass_tf.getText();
                if (s1.isEmpty() || s2.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Something is error!");
                    user_tf.setText(null);
                    pass_tf.setText(null);
                }
                else if(s1.equals("admin") && s2.equals("123")){
                    JOptionPane.showMessageDialog(null, "You've already an account!");
                    user_tf.setText(null);
                    pass_tf.setText(null);
                }
                else if(s1.equals("admin") && !s2.equals("123")){
                    JOptionPane.showMessageDialog(null, "Admin should try login");
                    user_tf.setText(null);
                    pass_tf.setText(null);
                }
                else {
                    JOptionPane.showMessageDialog(null, "Signed in");
                    user_tf.setText(null);
                    pass_tf.setText(null);
                }
            }
        });
    }

    Login() {
        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(800, 600);
//        login.setVisible(true);

        c = this.getContentPane();
        c.setLayout(null);
        c.setBackground(Color.BLACK);

        login_body();

    }

    public static void main(String[] args) {
        Login login = new Login();
        login.setVisible(true);
    }
}