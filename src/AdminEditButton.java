import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;

public class AdminEditButton extends DefaultCellEditor {

    private JButton btn;
    private AdminProductPage parent;

    public AdminEditButton(JCheckBox checkBox, AdminProductPage parent, MainFrame frame, String category) {
        super(checkBox);
        this.parent = parent;
        btn = new JButton("Edit");
        btn.addActionListener(e -> openEditDialog(frame, category));
    }

    private void openEditDialog( MainFrame frame, String category) {
        int row = parent.table.getSelectedRow();
        if (row < 0) return;

        int productId = (int) parent.table.getValueAt(row, 0);
        String name = parent.table.getValueAt(row, 1).toString();
        int qty = Integer.parseInt(parent.table.getValueAt(row, 2).toString());
        double price = Double.parseDouble(parent.table.getValueAt(row, 3).toString());

        JTextField nameF = new JTextField(name);
        JTextField qtyF = new JTextField(String.valueOf(qty));
        JTextField priceF = new JTextField(String.valueOf(price));

        Object[] fields = {
                "Product name:", nameF,
                "Stock (integer):", qtyF,
                "Price (number):", priceF
        };

        int option = JOptionPane.showConfirmDialog(parent, fields, "Edit Product", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String newName = nameF.getText().trim();
                int newQty = Integer.parseInt(qtyF.getText().trim());
                double newPrice = Double.parseDouble(priceF.getText().trim());

                boolean ok = db.ProductDAO.updateProduct(productId, newName, newQty, newPrice);
                if (ok) {
                    JOptionPane.showMessageDialog(parent, "Product updated.");
//                    ProductPage productPage = new ProductPage(frame,category);
                    parent.loadProducts();
                } else {
                    JOptionPane.showMessageDialog(parent, "Failed to update product.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "Invalid stock/price.");
            }
        }
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        return btn;
    }
}
