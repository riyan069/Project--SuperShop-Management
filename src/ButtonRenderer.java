import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class ButtonRenderer extends JButton implements TableCellRenderer {
    public String difbtn;
    public ButtonRenderer(String btnName) {
        setOpaque(true);
        difbtn = btnName;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        switch (difbtn) {
            case "Buy":
                setText("Buy");
                break;
            case "Edit":
                setText("Edit");
                break;
            case "Delete":
                setText("Delete");
                break;
        }

        return this;
    }
}
