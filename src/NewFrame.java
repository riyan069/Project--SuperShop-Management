import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class NewFrame extends JFrame {

    private ImageIcon icon, label_img;
    private Container c;
    private JLabel user_label, pass_label, label_back;
    private Font f;
    private JTextField user_tf;
    private JPasswordField pass_pf;
    private JButton btn1;
    private Cursor crsr;

    public void text_fields() {
        f = new Font("MV Boli", Font.PLAIN, 14);

        user_tf = new JTextField("user@");
        user_tf.setBounds(234, 100, 120, 25);
        user_tf.setFont(f);
        c.add(user_tf);

        pass_pf = new JPasswordField();
        pass_pf.setBounds(234, 120, 120, 25);
        pass_pf.setFont(f);
        pass_pf.setEchoChar('*');
        c.add(pass_pf);

        Handler handler = new Handler();
        user_tf.addActionListener(handler);
        pass_pf.addActionListener(handler);

        Clr clr = new Clr();
        btn1.addActionListener(clr);



    }

    class Handler implements ActionListener {

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == user_tf) {
                String s = user_tf.getText();
                if (s.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter something !!");
                } else {
                    JOptionPane.showMessageDialog(null, "User data saved");
                }
            } else {
                char[] s = pass_pf.getPassword();
                if (s.length == 0) {
                    JOptionPane.showMessageDialog(null, "Please enter something !!");
                } else {
                    JOptionPane.showMessageDialog(null, "password data saved");
                }
            }


        }
    }

    class Clr implements ActionListener{
        public void actionPerformed(ActionEvent e){
            user_tf.setText(null);
            pass_pf.setText(null);

            JOptionPane.showMessageDialog(null, "Data saved");
        }
    }

    public void initComp() {
        icon = new ImageIcon("inputBox/penIcon.png");
        this.setIconImage(icon.getImage());

        c = this.getContentPane();
        c.setLayout(null);
        c.setBackground(Color.darkGray);



        f = new Font("MV Boli", Font.PLAIN, 14);

        user_label = new JLabel("Enter your username: ");
        user_label.setBounds(75, 100, 158, 25);
        user_label.setForeground(Color.white);
        user_label.setFont(f);
        user_label.setOpaque(true);
        user_label.setBackground(Color.darkGray);
        user_label.setToolTipText("Enter your username");
        c.add(user_label);

        pass_label = new JLabel("Enter your password: ");
        pass_label.setBounds(75, 120, 158, 25);
        pass_label.setForeground(Color.white);
        pass_label.setFont(f);
        pass_label.setOpaque(true);
        pass_label.setBackground(Color.darkGray);
        c.add(pass_label);

        crsr = new Cursor(Cursor.HAND_CURSOR);

        btn1 = new JButton("Submit");
        btn1.setBounds(160, 150, 90, 30);
        btn1.setFont(f);
        btn1.setCursor(crsr);
        c.add(btn1);

        text_fields();

        label_img = new ImageIcon("inputBox/label_back.jpg");
        label_back = new JLabel(label_img);
        label_back.setBounds(19, 23, label_img.getIconWidth() - 400, label_img.getIconHeight() - 150);
        c.add(label_back);

    }

    NewFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(200, 50, 400, 400);
        setTitle("New Frame");
        setResizable(false);

        initComp();

    }

    public static void main(String[] args) {

        NewFrame frame = new NewFrame();

        frame.setVisible(true);

        // nf frame2 = new nf();
        // frame2.setVisible(true);
    }
}

// class nf extends NewFrame {hjbb
//     nf() {
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//         setBounds(100, 50, 300, 300);
//         setTitle("Frame 2nd");
//         setResizable(false);
//         ImageIcon icon = new ImageIcon("logo.png");
//         // this.setIconImage(icon.getImage());
//     }
// }