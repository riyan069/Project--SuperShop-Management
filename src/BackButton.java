import javax.swing.*;
import java.awt.*;

public class BackButton extends JButton {

    public BackButton(MainFrame frame, String backToPage) {
        super("Back");
        setBounds(50, 50, 80, 25);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addActionListener(e -> frame.showPage(backToPage));
    }
}
