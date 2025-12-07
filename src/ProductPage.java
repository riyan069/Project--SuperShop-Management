import db.Product;
import db.ProductDAO;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProductPage extends JPanel {

    JTable table;
    JScrollPane scrollPane;

    public ProductPage(MainFrame frame, String category) {

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        String[] col = {"Product Name", "Price", "Quantity"};

        List<Product> list = ProductDAO.getProductsByCategory(category);
        String[][] data = new String[list.size()][3];

        for (int i = 0; i < list.size(); i++) {
            data[i][0] = list.get(i).productName;
            data[i][1] = String.valueOf(list.get(i).price);
            data[i][2] = String.valueOf(list.get(i).quantity);
        }

        table = new JTable(data, col);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 18));

        scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }
}
