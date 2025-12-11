import javax.swing.*;
import java.awt.*;

public class AdminCategoryPage extends JPanel {
    private Font fnt;

    public AdminCategoryPage(MainFrame frame) {
        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        fnt = new Font("Segoe UI", Font.PLAIN, 20);

        JLabel header = new JLabel("Choose Category to Manage");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(Color.WHITE);
        header.setBounds(220, 80, 400, 40);
        add(header);

        String[] cats = {"Food","BabyFood","Grocery","Sports","BeautyHealth","Stationary","Toys"};
        int x = 200, y = 160, gap = 60;
        for (int i = 0; i < cats.length; i++) {
            String cat = cats[i];
            JButton btn = new JButton(cat);
            btn.setBounds(x, y + i * gap, 280, 40);
            btn.setFont(fnt);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                frame.showPage("admin_product_" + cat);
            });
            add(btn);
        }

        add(new BackButton(frame, "admin"));
    }
}
