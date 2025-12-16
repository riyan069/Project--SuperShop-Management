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
    private  ProductPage productPage;

    public BuyButtonEditor(JCheckBox checkBox, JTable table, MainFrame frame, ProductPage productPage) {
        super(checkBox);
        this.frame = frame;
        this.table = table;
        this.currentCat = currentCat;
        this.productPage = productPage;

        btn = new JButton("Buy");

        btn.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row < 0) return;

            String productName = table.getValueAt(row, 0).toString();
            int stock = Integer.parseInt(table.getValueAt(row, 1).toString());
            double price = Double.parseDouble(table.getValueAt(row, 2).toString());

            int productId = ProductDAO.getProductId(productName);
            String qtyStr = JOptionPane.showInputDialog(null, "Enter quantity:", "Buy " + productName, JOptionPane.PLAIN_MESSAGE);

            if (qtyStr == null || qtyStr.isEmpty()) return;

            int quantity = Integer.parseInt(qtyStr);

            Product p = new Product(productId, productName, currentCat, price, quantity);
            ProductDAO.productUpdateAfterSell(productName,quantity);
            if ( ProductDAO.productUpdateAfterSell(productName,quantity)){
                CartDAO.addToCart(UserLogin.CurrentUserName, p, quantity);
                CartPage.loadCart(UserLogin.CurrentUserName);
                productPage.loadProducts();
                JOptionPane.showMessageDialog(null, "Added to cart!");
            }
            else {
                JOptionPane.showMessageDialog(null, "Stock Out!");
            }


        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int col) {
        return btn;
    }
}
