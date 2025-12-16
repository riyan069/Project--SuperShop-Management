import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ChooseLoginPage extends JPanel {

    private JLabel background, titleLabel,qt_label,backLogo;
    private JButton adminBtn, userBtn;
    private Font fnt, qt_font, btn_fnt;
    private Cursor crsr;

    private JButton test;

    public ChooseLoginPage(MainFrame frame) {

        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        ImageIcon bgImg = new ImageIcon("images/log_back.jpg");
        background = new JLabel(bgImg);
        background.setBounds(-10, 0, 800, 600);

        fnt = new Font("MV Boli", Font.PLAIN, 25);

        titleLabel = new JLabel("Choose Login Type");
        titleLabel.setFont(fnt);
        titleLabel.setForeground(new Color(255, 255, 255));
        titleLabel.setBounds(480, 200, 400, 50);
        add(titleLabel);

        crsr = new Cursor(Cursor.HAND_CURSOR);

        Color hoverBg = Color.WHITE;
        Color normalBg = new Color(153, 255, 204);
        Color textColor = Color.BLACK;

        btn_fnt = new Font("Segoe UI", Font.BOLD, 15);

        ImageIcon back_icon = new ImageIcon("images/logo_image.png");
        Image back_img = back_icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
        backLogo = new JLabel(new ImageIcon(back_img));
        backLogo.setBounds(527, 67, 120, 120);
        add(backLogo);

        adminBtn = new JButton("Admin Login");
        adminBtn.setBounds(490, 270, 200, 40);
        adminBtn.setFont(btn_fnt);
        adminBtn.setCursor(crsr);
        adminBtn.setBackground(normalBg);
        adminBtn.setForeground(textColor);
        add(adminBtn);


        userBtn = new JButton("User Login");
        userBtn.setBounds(490, 350, 200, 40);
        userBtn.setFont(btn_fnt);
        userBtn.setCursor(crsr);
        userBtn.setBackground(normalBg);
        userBtn.setForeground(textColor);
        add(userBtn);

        adminBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                adminBtn.setBackground(hoverBg);
            }
            public void mouseExited(MouseEvent e) {
                adminBtn.setBackground(normalBg);
            }
        });

        userBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                userBtn.setBackground(hoverBg);
            }
            public void mouseExited(MouseEvent e) {
                userBtn.setBackground(normalBg);
            }
        });

        adminBtn.addActionListener(e -> frame.showPage("adminLogin"));
        userBtn.addActionListener(e -> frame.showPage("userLogin"));

        qt_font = new Font("MV Boli", Font.PLAIN, 15);

        qt_label = new JLabel("“More Than Shopping — It’s Smart, It’s Fast, It’s Yours!”");
        qt_label.setBounds(220, 546, 400, 30);
        qt_label.setFont(qt_font);
        qt_label.setForeground(Color.decode("#00b359"));
        add(qt_label);

        test = new JButton("Admin Login");
        test.setBounds(750, 570, 200, 40);
//        test.setFont(new Font("MV Boli", Font.PLAIN, 20));
        test.setCursor(crsr);
        test.setBackground(normalBg);
        test.setForeground(textColor);
//        add(test);
        test.addActionListener(e -> frame.showPage("userItemCat"));


        add(background);
    }
}
