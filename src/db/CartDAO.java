package db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public static boolean addToCart(String CurrentUserName, Product product, int qty) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                System.out.println("addToCart: DB connection is null");
                return false;
            }

            String query_cart = "INSERT INTO cart(user_id, user_name, product_id, product_name, price, quantity, total_price) VALUES (?,?,?,?,?,?,?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(query_cart)) {
                preparedStatement.setInt(1, getUser_id(CurrentUserName));
                preparedStatement.setString(2, CurrentUserName);
                preparedStatement.setInt(3, product.product_id);
                preparedStatement.setString(4, product.product_name);
                preparedStatement.setDouble(5, product.price);
                preparedStatement.setInt(6, qty);
                preparedStatement.setDouble(7, qty * product.price);

                int rows = preparedStatement.executeUpdate();
                return rows > 0;
            }
        } catch (Exception e) {
            System.out.println("Error addToCart: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }



    public static int getUser_id(String userName) {
        try {
            Connection connection = DBConnection.getConnection();
            String query_getUserId = "SELECT (user_id) FROM user_sign WHERE user_name = ?";


            assert connection != null;
            PreparedStatement preparedStatement = connection.prepareStatement(query_getUserId);
            preparedStatement.setString(1,userName);

            ResultSet resultSet = preparedStatement.executeQuery();


            if (resultSet.next()) {
                System.out.println(userName);
                return resultSet.getInt("user_id");
            }
        } catch (Exception e) {
            System.out.println("Error getting user_id to add to cart: " + e.getMessage());
        }
        return 0;
    }

    public static List<CartItem> getUserCart(String userName) {
        String user_name = userName;
        List<CartItem> list = new ArrayList<>();

        try {
            Connection connection = DBConnection.getConnection();
            String query_cart = "SELECT * FROM cart WHERE user_name = ?";

            PreparedStatement preparedStatement = connection.prepareStatement(query_cart);
            preparedStatement.setString(1, userName);

            ResultSet resultset = preparedStatement.executeQuery();

            while (resultset.next()) {
                CartItem item = new CartItem(
                        resultset.getInt("cart_id"),
                        resultset.getString("product_name"),
                        resultset.getInt("quantity"),
                        resultset.getDouble("price"),
                        resultset.getDouble("total_price")
                );
                list.add(item);
            }
            System.out.println(user_name);
            return list;

        } catch (Exception e) {
            System.out.println("Error getUserCart: " + e.getMessage());
            return list;
        }


    }

    public static boolean clearCart(String userName) {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement preparedStatement = conn.prepareStatement("DELETE FROM cart WHERE user_name=?");
            preparedStatement.setString(1, userName);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
