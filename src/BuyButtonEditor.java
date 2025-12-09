import db.CartDAO;
import db.Product;
import db.ProductDAO;

import javax.swing.*;
import java.awt.*;

public class BuyButtonEditor extends DefaultCellEditor{

    private JButton btn;
    private JTable table;
    private MainFrame frame;
    private String currentCat;

    public BuyButtonEditor(JCheckBox checkBox, JTable table, MainFrame frame, String currentCat) {
        super(checkBox);
        this.frame = frame;
        this.table = table;
        this.currentCat = currentCat;

        btn = new JButton("Buy");

        btn.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row < 0) return;

            String productName = table.getValueAt(row, 0).toString();
            int stock = Integer.parseInt(table.getValueAt(row, 1).toString());
            double price = Double.parseDouble(table.getValueAt(row, 2).toString());
            
            int productId = ProductDAO.getProductId(currentCat);
            String qtyStr = JOptionPane.showInputDialog(null, "Enter quantity:", "Buy " + productName, JOptionPane.PLAIN_MESSAGE);

            if (qtyStr == null || qtyStr.isEmpty()) return;

            int qty = Integer.parseInt(qtyStr);

            Product p = new Product(productId, productName, "", price, qty);

            UserLogin userLogin = new UserLogin(MainFrame frame);

            CartDAO.addToCart(currentCat, p, qty);

            JOptionPane.showMessageDialog(null, "Added to cart!");
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int col) {
        return btn;
    }
}
