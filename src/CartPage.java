import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import db.CartDAO;
import db.CartItem;

public class CartPage extends JPanel {

    private MainFrame frame;
    private static DefaultTableModel model;
    private static String userNameLogged = UserLogin.CurrentUserName;
    private static JLabel totalLabel;

    public CartPage(MainFrame frame) {

        this.frame = frame;

        setLayout(new BorderLayout());
        setBackground(Color.decode("#0c382b"));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.decode("#0c382b"));

        JButton backBtn = new JButton("← Back");
        backBtn.addActionListener(e -> frame.showPage("userItemCat"));

        JLabel head = new JLabel("Your Cart", SwingConstants.CENTER);
        head.setFont(new Font("Segoe UI", Font.BOLD, 24));
        head.setForeground(Color.WHITE);

        top.add(backBtn, BorderLayout.WEST);
        top.add(head, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        String[] col = {"Name", "Qty", "Price", "Total"};
        model = new DefaultTableModel(col, 0);

        JTable table = new JTable(model);
        table.setRowHeight(28);

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);


        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.decode("#0c382b"));

        totalLabel = new JLabel("Total: 0.0");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(Color.WHITE);

        JButton checkoutBtn = new JButton("Checkout");
        checkoutBtn.addActionListener(e -> checkout());

        bottom.add(totalLabel, BorderLayout.WEST);
        bottom.add(checkoutBtn, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);
    }

    public static void loadCart(String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            System.out.println("ERROR: userName is NULL. Cart cannot load.");
            return;
        }

        model.setRowCount(0);
        double sum = 0;

        List<CartItem> list = CartDAO.getUserCart(userName);
        System.out.println("Loaded cart for user: " + userName);

        for (CartItem item : list) {
            model.addRow(new Object[]{item.product_name, item.quantity, item.price, item.total_price});
            sum += item.total_price;
        }

        totalLabel.setText("Total: " + sum);
    }

    private void checkout() {
        JOptionPane.showMessageDialog(this,
                "Order placed successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

        CartDAO.clearCart(userNameLogged);
        loadCart(userNameLogged);
    }
}
