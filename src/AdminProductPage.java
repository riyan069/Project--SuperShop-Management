import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import db.Product;
import db.ProductDAO;
import db.UserDAO;

public class AdminProductPage extends JPanel {

    private MainFrame frame;
    JTable table;
    private DefaultTableModel model;
    private String category;

    public AdminProductPage(MainFrame frame, String category) {
        this.frame = frame;
        this.category = category;

        setLayout(new BorderLayout());
        setBackground(Color.decode("#0c382b"));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.decode("#0c382b"));

        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        backBtn.addActionListener(e -> frame.showPage("adminCategories"));

        JLabel title = new JLabel("Manage — " + category, SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        top.add(backBtn, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Stock", "Price", "Edit", "Delete"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) {
                return col == 4 || col == 5;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);

        //  ID column visually hide korar jonno
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        table.getColumn("Edit").setCellRenderer(new ButtonRenderer("Edit"));
        table.getColumn("Edit").setCellEditor(new AdminEditButton(new JCheckBox(), this, frame, category));

        table.getColumn("Delete").setCellRenderer(new ButtonRenderer("Delete"));
        table.getColumn("Delete").setCellEditor(new AdminDeleteButton(new JCheckBox(), this, frame, category));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.decode("#0c382b"));
        JButton addBtn = new JButton("Add Product");
        addBtn.addActionListener(e -> openAddDialog());
        bottom.add(addBtn);
        add(bottom, BorderLayout.SOUTH);


        loadProducts();
    }

    public void loadProducts() {
        model.setRowCount(0);
        List<Product> list = ProductDAO.getProductsByCategory(category);
        for (Product p : list) {
            model.addRow(new Object[] {
                    p.product_id,
                    p.product_name,
                    p.quantity,
                    p.price,
                    "Edit",
                    "Delete"
            });
        }
    }

    private void openAddDialog() {
        JTextField nameF = new JTextField();
        JTextField qtyF = new JTextField();
        JTextField priceF = new JTextField();

        Object[] fields = {
                "Product name:", nameF,
                "Stock (integer):", qtyF,
                "Price (number):", priceF
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Product", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                int qty = Integer.parseInt(qtyF.getText().trim());
                double price = Double.parseDouble(priceF.getText().trim());

                boolean ok = ProductDAO.addProduct(name, qty, price, category);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Product added.");
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add product.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid stock/price.");
            }
        }

    }
}
