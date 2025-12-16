package db;

import java.sql.*;

public class DashboardDAO {

    public static int getTotalProducts() {
        return getCount("SELECT COUNT(*) FROM products");
    }

    public static int getTotalUsers() {
        return getCount("SELECT COUNT(*) FROM user_sign");
    }

    public static int getTotalOrders() {
        return getCount("SELECT COUNT(*) FROM cart");
    }

    public static int getLowStockCount() {
        return getCount("SELECT COUNT(*) FROM products WHERE quantity <= 5");
    }

    private static int getCount(String query) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);

        } catch (Exception e) {
            System.out.println("DashboardDAO Error: " + e.getMessage());
        }
        return 0;
    }
}
