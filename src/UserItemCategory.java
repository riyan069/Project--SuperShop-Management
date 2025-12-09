import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UserItemCategory extends JPanel {

    private Font fnt;
    private JLabel header;

    public UserItemCategory(MainFrame frame) {

        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        fnt = new Font("Segoe UI", Font.PLAIN, 20);

        header =  new JLabel("Choose Your Shopping Category");
        header.setBounds(220, 100, 400, 30);
        header.setFont(new Font("Segoe UI", Font.PLAIN, 25));
        header.setForeground(Color.white);
        add(header);

        int left1 = 150;
        int upper1 = 200;

        int left2 = 430;
        int upper2 = 200;

        int gap = 60;

        addCategory(left1, upper1, "Food", "images/cat_images/food_icon.png", frame);
        addCategory(left1, upper1 + gap, "Baby Food", "images/cat_images/baby_icon.png", frame);
        addCategory(left1, upper1 + gap * 2, "Grocery", "images/cat_images/grocery_icon.png", frame);
        addCategory(left1, upper1 + gap * 3, "Sports", "images/cat_images/sports_icon.png", frame);
        addCategory(left2, upper2 , "Beauty & Health", "images/cat_images/beauty_care_icon.png", frame);
        addCategory(left2, upper2 + gap , "Stationaries", "images/cat_images/stationary_icon.png", frame);
        addCategory(left2, upper2 + gap * 2, "Toys", "images/cat_images/toy_icon.png", frame);


        add(new BackButton(frame, "user"));
        addDesign();
    }

    public void addDesign() {
        ImageIcon img = new ImageIcon("images/cat_images/grass.png");
        Image scaled = img.getImage().getScaledInstance(img.getIconWidth(), img.getIconHeight(), Image.SCALE_SMOOTH);
        JLabel imgLabel = new JLabel(new ImageIcon(scaled));

        imgLabel.setBounds(-25, 350, img.getIconWidth(), img.getIconHeight());
        add(imgLabel);
    }


    private void addCategory(int x, int y, String name, String imagePath, MainFrame frame) {

        ImageIcon icon = new ImageIcon(imagePath);
        Image scaledImg = icon.getImage().getScaledInstance(38, 38, Image.SCALE_SMOOTH);
        icon = new ImageIcon(scaledImg);

        JButton btn = new JButton(name, icon);

        btn.setBounds(x, y, 260, 45);
        btn.setFont(fnt);
        btn.setForeground(Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);

        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(new Color(255, 255, 255, 220));
                btn.setFont(btn.getFont().deriveFont(Font.BOLD, 20f));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(new Color(204, 255, 255));
                btn.setFont(fnt);
            }
        });
        btn.addActionListener(ae -> {
            switch (name) {
                case "Food":
                    frame.showPage("food");
                    break;
                case "Baby Food":
                    frame.showPage("babyFood");
                    break;
                case "Grocery":
                    frame.showPage("grocery");
                    break;
                case "Sports":
                    frame.showPage("sports");
                    break;
                case "Beauty & Health":
                    frame.showPage("beautyHealth");
                    break;
                case "Stationaries":
                    frame.showPage("stationary");
                    break;
                case "Toys":
                    frame.showPage("toys");
                    break;
                default:
                    System.out.println("Unknown category: " + name);
            }
        });


        add(btn);
    }
}
