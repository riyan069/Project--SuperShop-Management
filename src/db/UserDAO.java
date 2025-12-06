package db;

import java.sql.*;

public class UserDAO {
    public static boolean insertUser(String u_name, String u_pass) {
        try {
            Connection connection = DBConnection.getConnection();
            String query_insert = "INSERT INTO user_sign (user_name, user_pass) VALUES (?,?)";
            PreparedStatement preparedStatement = connection.prepareStatement(query_insert);
            preparedStatement.setString(1, u_name);
            preparedStatement.setString(2, u_pass);

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("New username and password created");
            }
            return rowsAffected > 0 ;
        } catch (Exception e) {
            System.out.println("New username and password not created");
            return false;
        }
    }

    public static boolean checkLogin(String u_name, String u_pass) {
        try {
            Connection connection = DBConnection.getConnection();
            String query_check = "SELECT * FROM user_sign WHERE user_name = ? AND user_pass = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query_check);
            preparedStatement.setString(1, u_name);
            preparedStatement.setString(2, u_pass);

            ResultSet resultSet = preparedStatement.getResultSet();
            if (resultSet.next()) {
                System.out.println("User login data found");
            }
            return resultSet.next() ;
        } catch (Exception e) {
            System.out.println("User login data NOT found");
            return false;
        }
    }
}
