import javax.swing.*;
import java.awt.*;

public class AdminDeleteButton extends DefaultCellEditor {

    private JButton btn;
    private AdminProductPage parent;

    public AdminDeleteButton(JCheckBox checkBox, AdminProductPage parent, MainFrame frame, String category ) {
        super(checkBox);
        this.parent = parent;
        btn = new JButton("Delete");
        btn.addActionListener(e -> {
            int row = parent.table.getSelectedRow();
            if (row < 0) return;
            int productId = (int) parent.table.getValueAt(row, 0);
            int option = JOptionPane.showConfirmDialog(parent, "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                boolean ok = db.ProductDAO.deleteProduct(productId);
                if (ok) {
                    JOptionPane.showMessageDialog(parent, "Deleted.");
                    parent.loadProducts();
                } else {
                    JOptionPane.showMessageDialog(parent, "Failed to delete.");
                }
            }
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        return btn;
    }
}
