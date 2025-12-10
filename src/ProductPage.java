import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import db.Product;
import db.ProductDAO;

public class ProductPage extends JPanel {

    private MainFrame frame;
    private JTable table;
    private DefaultTableModel model;
    private String category;

    public ProductPage(MainFrame frame, String category) {

        this.frame = frame;
        this.category = category;

        setLayout(new BorderLayout());
        setBackground(Color.decode("#0c382b"));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.decode("#0c382b"));

        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        backBtn.addActionListener(e -> frame.showPage("userItemCat"));

        JLabel title = new JLabel(category + " Products", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        topPanel.add(backBtn, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Product Name", "Stock", "Price", "Buy"};
        model = new DefaultTableModel(columns, 0);

        table = new JTable(model);
        table.setRowHeight(30);

        table.getColumn("Buy").setCellRenderer(new ButtonRenderer());
        table.getColumn("Buy").setCellEditor(new BuyButtonEditor(new JCheckBox(),table, frame, category));

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadProducts();
    }

    private void loadProducts() {
        model.setRowCount(0);

        List<Product> list = ProductDAO.getProductsByCategory(category);

        for (Product p : list) {
            model.addRow(new Object[]{
                    p.product_name,
                    p.quantity,
                    p.price,
                    "Buy"
            });
        }
    }
}
