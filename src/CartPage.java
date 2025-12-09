import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import db.CartDAO;
import db.CartItem;

public class CartPage extends JPanel {

    private MainFrame frame;
    private String userName;
    private DefaultTableModel model;
    private JLabel totalLabel;

    public CartPage(MainFrame frame, String userName) {

        this.frame = frame;
        this.userName = userName;

        setLayout(new BorderLayout());
        setBackground(Color.decode("#0c382b"));

        // TOP BAR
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

        // TABLE
        String[] col = {"Name", "Qty", "Price", "Total"};
        model = new DefaultTableModel(col, 0);

        JTable table = new JTable(model);
        table.setRowHeight(28);

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // BOTTOM PANEL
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

        loadCart();
    }

    private void loadCart() {
        model.setRowCount(0);
        double sum = 0;

        List<CartItem> list = CartDAO.getUserCart(userName);

        for (CartItem item : list) {
            model.addRow(new Object[]{item.name, item.qty, item.price, item.total});
            sum += item.total;
        }

        totalLabel.setText("Total: " + sum);
    }

    private void checkout() {
        JOptionPane.showMessageDialog(this,
                "Order placed successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

        CartDAO.clearCart(userName);
        loadCart();
    }
}
