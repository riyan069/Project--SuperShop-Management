import javax.swing.*;
import java.awt.*;

public class UserLogin extends JPanel {
    private Image bgImg;
    private JLabel user_label, pass_label, background, userIcon,passIcon,clrIcon,qt_label;
    private JTextField user_tf;
    private JPasswordField pass_tf;
    private JButton sbmt, clr, sign;
    private Font fnt, qt_font;
    private Cursor crsr;
    private Container c;

    public UserLogin(MainFrame frame) {

        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        ImageIcon bgImg = new ImageIcon("images/log_back.jpg");
        background = new JLabel(bgImg);
        background.setBounds(-10,0,800,600);


        fnt = new Font("MV Boli", Font.PLAIN, 20);

//        user_label = new JLabel("user");
//        user_label.setBounds(450, 150, 100, 100);
//        user_label.setFont(fnt);
//        user_label.setForeground(Color.WHITE);
//        add(user_label);

        ImageIcon uicon = new ImageIcon("images/user_icon.png");
        Image u_img = uicon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
         userIcon = new JLabel(new ImageIcon(u_img));
        userIcon.setBounds(450, 180, 40, 40);
        add(userIcon);

        user_tf = new JTextField();
        user_tf.setFont(fnt);
        user_tf.setBounds(500, 188, 200, 30);
        add(user_tf);

//        pass_label = new JLabel("pass");
//        pass_label.setBounds(450, 200, 100, 100);
//        pass_label.setFont(fnt);
//        pass_label.setForeground(Color.WHITE);ffffffff
//        add(pass_label);

        ImageIcon picon = new ImageIcon("images/pass_icon2.png");
        Image p_img = picon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
        passIcon = new JLabel(new ImageIcon(p_img));
        passIcon.setBounds(450, 235, 45, 45);
        add(passIcon);

        pass_tf = new JPasswordField();
        pass_tf.setFont(fnt);
        pass_tf.setBounds(500, 238, 200, 30);
        pass_tf.setEchoChar('*');
        add(pass_tf);

        crsr = new Cursor(Cursor.HAND_CURSOR);

//        clr = new JButton("Clear");
//        clr.setBounds(718, 240, 65, 20);
//        clr.setCursor(crsr);
//        add(clr);

        ImageIcon cIcon = new ImageIcon("images/clear_icon.png");
        Image clr_img = cIcon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);

        clr = new JButton(new ImageIcon(clr_img));
        clr.setBounds(710, 230, 40, 40);
        clr.setCursor(crsr);
        clr.setBorderPainted(false);
        clr.setContentAreaFilled(false);
        add(clr);

        clr.addActionListener(ae -> {
            user_tf.setText("");
            pass_tf.setText("");
        });


        sbmt = new JButton("Login");
        sbmt.setBounds(470, 300, 100, 30);
        sbmt.setCursor(crsr);
        add(sbmt);

        sign = new JButton("Sign up");
        sign.setBounds(600, 300, 100, 30);
        sign.setCursor(crsr);
        add(sign);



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
//                JOptionPane.showMessageDialog(null, "Logged in");
                frame.showPage("user");
            }
        });

        Color hoverBg = new Color(255, 255, 255); // #0c382b
        Color normalBg = new Color(153, 255, 204);
        Color textColor = Color.BLACK;

        sbmt.setBackground(normalBg);
        sbmt.setForeground(textColor);
        sign.setBackground(normalBg);
        sign.setForeground(textColor);

        sbmt.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                sbmt.setBackground(hoverBg);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                sbmt.setBackground(normalBg);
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

        sign.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                sign.setBackground(hoverBg);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                sign.setBackground(normalBg);
            }
        });

        qt_font = new Font("MV Boli", Font.PLAIN, 15);

        qt_label = new JLabel("“More Than Shopping — It’s Smart, It’s Fast, It’s Yours!”");
        qt_label.setBounds(220, 546, 400, 30);
        qt_label.setFont(qt_font);
        qt_label.setForeground(Color.decode("#00b359"));
        add(qt_label);


        add(new BackButton(frame, "choose"));
        add(background);
    }
}
