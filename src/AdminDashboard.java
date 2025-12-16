import javax.swing.*;
import java.awt.*;
import db.DashboardDAO;

public class AdminDashboard extends JPanel {

    private JLabel totalProductsLbl;
    private JLabel totalUsersLbl;
    private JLabel totalOrdersLbl;
    private JLabel lowStockLbl;

    public AdminDashboard(MainFrame frame) {

        setLayout(new BorderLayout());
        setBackground(Color.decode("#0c382b"));

        JLabel title = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(190, 255, 230));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.decode("#0c382b"));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(Color.decode("#0c382b"));
        leftPanel.add(new BackButton(frame, "admin"));

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);


        JPanel cardPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        cardPanel.setBackground(Color.decode("#0c382b"));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 60, 60, 60));

        totalProductsLbl = createCard("Total Products");
        totalUsersLbl = createCard("Total Users");
        totalOrdersLbl = createCard("Remaining Orders");
        lowStockLbl = createCard("Low Stock Items");

        cardPanel.add(totalProductsLbl.getParent());
        cardPanel.add(totalUsersLbl.getParent());
        cardPanel.add(totalOrdersLbl.getParent());
        cardPanel.add(lowStockLbl.getParent());

        add(cardPanel, BorderLayout.CENTER);

        loadDashboardData();


    }

    private JLabel createCard(String title) {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0, 130, 90));
        panel.setBorder(BorderFactory.createLineBorder(new Color(0, 180, 130), 2));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel valueLbl = new JLabel("0", SwingConstants.CENTER);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 38));
        valueLbl.setForeground(new Color(220, 255, 240));

        panel.add(titleLbl, BorderLayout.NORTH);
        panel.add(valueLbl, BorderLayout.CENTER);

        valueLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.setPreferredSize(new Dimension(200, 140));

        valueLbl.setOpaque(false);
        valueLbl.putClientProperty("panel", panel);

        return valueLbl;
    }

    private void loadDashboardData() {

        totalProductsLbl.setText(String.valueOf(DashboardDAO.getTotalProducts()));
        totalUsersLbl.setText(String.valueOf(DashboardDAO.getTotalUsers()));
        totalOrdersLbl.setText(String.valueOf(DashboardDAO.getTotalOrders()));
        lowStockLbl.setText(String.valueOf(DashboardDAO.getLowStockCount()));
    }
}
