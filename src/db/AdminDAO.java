package db;

import java.sql.*;

public class AdminDAO {
    public static boolean checkLogin(String a_name, String a_pass) {
        try {
            Connection connection = DBConnection.getConnection();
            String query_check = "SELECT * FROM admin_sign WHERE admin_user = ? AND admin_pass = ?";
            assert connection != null;
            PreparedStatement preparedStatement = connection.prepareStatement(query_check);
            preparedStatement.setString(1, a_name);
            preparedStatement.setString(2, a_pass);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                System.out.println("User login data found");
                return true;
            }
            else{
                System.out.println("User login data NOT found");
                return false;
            }

        } catch (Exception e) {
            System.out.println("Exception in checkLogin :admin");
            return false;
        }
    }
}
