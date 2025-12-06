package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {

    private static final String url = "jdbc:mysql://127.0.0.1:3306/user_sign";
    private static final String username = "riyan";
    private static final String password = "Riyan123!";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    public static Connection getConnection() {
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            Statement statement = connection.createStatement();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }


}
