package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public static List<Product> getProductsByCategory(String category) {
        List<Product> list = new ArrayList<>();

        try {
            Connection connection = DBConnection.getConnection();
            String query_product = "SELECT * FROM products WHERE category=?";
            assert connection != null;
            PreparedStatement preparedStatement = connection.prepareStatement(query_product);
            preparedStatement.setString(1, category);

            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                Product product = new Product(resultSet.getInt("product_id"), resultSet.getString("product_name"), resultSet.getString("category"), resultSet.getDouble("price"), resultSet.getInt("quantity"));
                list.add(product);
            }
        } catch (Exception e) {
            System.out.println("Exception in getProductByCategory :user");
        }
        return list;
    }

    public static int getProductId(String category) {

        try {
            Connection connection = DBConnection.getConnection();
            String query_productId = "SELECT (product_id) FROM products WHERE category=?";
            assert connection != null;
            PreparedStatement preparedStatement = connection.prepareStatement(query_productId);
            preparedStatement.setString(1, category);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("product_id");
            }
        } catch (Exception e) {
            System.out.println("Exception in getProductId :user");
        }
        return -1;
    }
}
