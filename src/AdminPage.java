import javax.swing.*;
import java.awt.*;

public class AdminPage extends JPanel {

    private JButton ad_item, mngmnt, settings;
    private Cursor crsr;

    public AdminPage(MainFrame frame) {
        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        crsr = new Cursor(Cursor.HAND_CURSOR);

        ad_item = new JButton("Items");
        ad_item.setBounds(300, 150, 150, 30);
        add(ad_item);

        mngmnt = new JButton("Management");
        mngmnt.setBounds(300, 200, 150, 30);
        add(mngmnt);

        settings = new JButton("Settings");
        settings.setBounds(300, 250, 150, 30);
        add(settings);

        settings.addActionListener(e -> frame.showPage("changePass"));

        add(new BackButton(frame, "adminLogin"));
    }
}
