import javax.swing.*;
import java.awt.*;

public class BackButton extends JButton {

    public BackButton(MainFrame frame, String backToPage) {

        ImageIcon backIcon = new ImageIcon("images/back_btn.png");
        Image back_img = backIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);

        super.setIcon(new ImageIcon(back_img));
        setBounds(30, 30, 40, 40);
        setBorderPainted(false);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addActionListener(e -> frame.showPage(backToPage));
    }
}
