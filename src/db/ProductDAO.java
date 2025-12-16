package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public static boolean addProduct(String name, int quantity, double price, String category) {
        String sql = "INSERT INTO products(product_name, quantity, price, category) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, quantity);
            ps.setDouble(3, price);
            ps.setString(4, category);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error addProduct: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateProduct(int productId, String name, int quantity, double price) {
        String sql = "UPDATE products SET product_name = ?, quantity = ?, price = ? WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, quantity);
            ps.setDouble(3, price);
            ps.setInt(4, productId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error updateProduct: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error deleteProduct: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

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

    public static int getProductIdByName(String name) {
        int id = -1;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT product_id FROM products WHERE product_name = ?"
             )) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    id = rs.getInt("product_id");
                }
            }
        } catch (Exception e) {
            System.out.println("Error getProductIdByName: " + e.getMessage());
            e.printStackTrace();
        }
        return id;
    }


    public static int getProductId(String product_name) {

        try {
            Connection connection = DBConnection.getConnection();
            String query_productId = "SELECT product_id FROM products WHERE product_name = ?";
            assert connection != null;
            PreparedStatement preparedStatement = connection.prepareStatement(query_productId);
            preparedStatement.setString(1, product_name);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("product_id");
            }
        } catch (Exception e) {
            System.out.println("Exception in getProductId :user");
        }
        return -1;
    }

    public static boolean productUpdateAfterSell(String product_name, int quantity) {
        try {
            Connection connection = DBConnection.getConnection();
            String query_updateProduct = "UPDATE products SET quantity = quantity - ? WHERE product_name = ? AND quantity >= ?";
            assert connection != null;
            PreparedStatement preparedStatement = connection.prepareStatement(query_updateProduct);
            preparedStatement.setInt(1, quantity);
            preparedStatement.setString(2, product_name);

            preparedStatement.executeUpdate();
            return true;
        } catch (Exception e) {
//            System.out.println("Error productUpdateAfterSell: " + e.getMessage());
//            e.printStackTrace();
            return false;
        }
    }
}
