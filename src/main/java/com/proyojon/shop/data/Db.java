package com.proyojon.shop.data;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * Embedded H2 database: zero setup for whoever runs the app.
 * Data lives in ~/.proyojon-supershop (override with -Dshop.db=/path/to/db).
 */
public final class Db {
    private Db() {}

    private static String url;

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    public static void init() {
        try {
            String path = System.getProperty("shop.db");
            if (path == null) {
                Path dir = Path.of(System.getProperty("user.home"), ".proyojon-supershop");
                Files.createDirectories(dir);
                path = dir.resolve("shop").toString();
            }
            url = "jdbc:h2:" + path + ";DB_CLOSE_DELAY=-1";
            try (Connection c = get(); Statement s = c.createStatement()) {
                s.execute("""
                    CREATE TABLE IF NOT EXISTS users(
                      id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(60) UNIQUE NOT NULL,
                      pass_hash VARCHAR(200) NOT NULL, role VARCHAR(10) NOT NULL,
                      full_name VARCHAR(100), email VARCHAR(120), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)""");
                s.execute("""
                    CREATE TABLE IF NOT EXISTS categories(
                      id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(60) UNIQUE NOT NULL, icon VARCHAR(40) NOT NULL)""");
                s.execute("""
                    CREATE TABLE IF NOT EXISTS products(
                      id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(120) NOT NULL,
                      category_id INT NOT NULL REFERENCES categories(id), price DOUBLE NOT NULL,
                      stock INT NOT NULL, sku VARCHAR(30), description VARCHAR(400))""");
                s.execute("""
                    CREATE TABLE IF NOT EXISTS cart_items(
                      user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                      product_id INT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                      qty INT NOT NULL, PRIMARY KEY(user_id, product_id))""");
                s.execute("""
                    CREATE TABLE IF NOT EXISTS orders(
                      id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                      total DOUBLE NOT NULL, payment VARCHAR(30) NOT NULL, status VARCHAR(20) NOT NULL,
                      created_at TIMESTAMP NOT NULL)""");
                s.execute("""
                    CREATE TABLE IF NOT EXISTS order_items(
                      id INT AUTO_INCREMENT PRIMARY KEY, order_id INT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                      product_id INT REFERENCES products(id) ON DELETE SET NULL,
                      name VARCHAR(120) NOT NULL, price DOUBLE NOT NULL, qty INT NOT NULL)""");
                var rs = s.executeQuery("SELECT COUNT(*) FROM users");
                rs.next();
                if (rs.getInt(1) == 0) seed(c);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Database initialisation failed", e);
        }
    }

    // ---------------------------------------------------------------- demo data
    private static final String[][] CATEGORIES = {
            {"Food", "food_icon"}, {"Baby Food", "baby_icon"}, {"Grocery", "grocery_icon"},
            {"Sports", "sports_icon"}, {"Beauty & Health", "beauty_care_icon"},
            {"Stationery", "stationary_icon"}, {"Toys", "toy_icon"}};

    // category index, name, price, stock
    private static final Object[][] PRODUCTS = {
            {0, "Basmati Rice 5kg", 14.5, 64}, {0, "Fresh Whole Chicken", 9.9, 18}, {0, "Free-Range Eggs (12)", 4.2, 120},
            {0, "Sourdough Bread Loaf", 3.8, 4}, {0, "Greek Yogurt 500g", 3.1, 55}, {0, "Atlantic Salmon Fillet", 16.8, 12},
            {1, "Organic Baby Cereal", 6.4, 40}, {1, "Infant Formula Stage 1", 21.0, 26}, {1, "Fruit Puree Pouches (6)", 7.5, 3},
            {1, "Baby Wipes Sensitive", 4.9, 90}, {1, "Toddler Snack Puffs", 3.3, 70},
            {2, "Extra Virgin Olive Oil 1L", 12.9, 35}, {2, "Whole Wheat Flour 2kg", 3.6, 80}, {2, "Granulated Sugar 1kg", 1.9, 150},
            {2, "Premium Black Tea 100 bags", 5.8, 48}, {2, "Roasted Coffee Beans 500g", 11.4, 22}, {2, "Himalayan Pink Salt", 2.4, 5},
            {3, "Yoga Mat Pro 6mm", 24.0, 30}, {3, "Adjustable Dumbbell Set", 79.0, 9}, {3, "Training Football Size 5", 19.5, 41},
            {3, "Resistance Bands (5)", 15.9, 52}, {3, "Skipping Rope Speed", 8.5, 2},
            {4, "Vitamin C Serum 30ml", 18.9, 33}, {4, "SPF 50 Sunscreen", 12.5, 46}, {4, "Herbal Shampoo 400ml", 8.2, 60},
            {4, "Multivitamin 90 tabs", 14.9, 28}, {4, "Electric Toothbrush", 39.0, 14},
            {5, "A5 Hardcover Notebook", 5.5, 100}, {5, "Gel Pens Pack (10)", 4.4, 85}, {5, "Desk Organizer Set", 17.0, 20},
            {5, "Highlighters (6)", 3.9, 4}, {5, "Sticky Notes Bundle", 2.9, 130},
            {6, "Wooden Building Blocks 100pc", 22.0, 24}, {6, "Remote Control Car", 34.9, 11}, {6, "Plush Teddy Bear", 16.5, 37},
            {6, "1000-Piece Jigsaw Puzzle", 13.5, 19}, {6, "Kids Art & Craft Kit", 18.0, 5}};

    private static final String[][] CUSTOMERS = {
            {"demo", "Demo Customer", "demo@proyojon.shop"}, {"alice", "Alice Rahman", "alice@example.com"},
            {"bob", "Bob Karim", "bob@example.com"}, {"carol", "Carol Hossain", "carol@example.com"},
            {"david", "David Chowdhury", "david@example.com"}, {"emma", "Emma Islam", "emma@example.com"}};

    private static void seed(Connection c) throws SQLException {
        Random rnd = new Random(42);
        try (PreparedStatement u = c.prepareStatement(
                "INSERT INTO users(username,pass_hash,role,full_name,email,created_at) VALUES (?,?,?,?,?,?)")) {
            u.setString(1, "admin"); u.setString(2, Security.hash("admin123")); u.setString(3, "ADMIN");
            u.setString(4, "Shop Administrator"); u.setString(5, "admin@proyojon.shop");
            u.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now().minusDays(45))); u.executeUpdate();
            String customerHash = Security.hash("demo123");
            for (String[] cu : CUSTOMERS) {
                u.setString(1, cu[0]); u.setString(2, customerHash); u.setString(3, "CUSTOMER");
                u.setString(4, cu[1]); u.setString(5, cu[2]);
                u.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now().minusDays(20 + rnd.nextInt(25)))); u.executeUpdate();
            }
        }
        try (PreparedStatement p = c.prepareStatement("INSERT INTO categories(name,icon) VALUES (?,?)")) {
            for (String[] cat : CATEGORIES) { p.setString(1, cat[0]); p.setString(2, cat[1]); p.executeUpdate(); }
        }
        int n = 1000;
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO products(name,category_id,price,stock,sku,description) VALUES (?,?,?,?,?,?)")) {
            for (Object[] pr : PRODUCTS) {
                p.setString(1, (String) pr[0 + 1]); p.setInt(2, (Integer) pr[0] + 1); p.setDouble(3, (Double) pr[2]);
                p.setInt(4, (Integer) pr[3]); p.setString(5, "PRY-" + (n++));
                p.setString(6, "Quality " + ((String) pr[1]).toLowerCase() + " - carefully sourced and ready to ship."); p.executeUpdate();
            }
        }
        // ~70 historic orders across the last 14 days so the dashboard has a story to tell
        String[] pay = {"Card", "Cash on Delivery", "Mobile Wallet"};
        String[] st = {"DELIVERED", "DELIVERED", "DELIVERED", "SHIPPED", "PROCESSING"};
        try (PreparedStatement o = c.prepareStatement(
                "INSERT INTO orders(user_id,total,payment,status,created_at) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
             PreparedStatement oi = c.prepareStatement(
                     "INSERT INTO order_items(order_id,product_id,name,price,qty) VALUES (?,?,?,?,?)")) {
            for (int i = 0; i < 70; i++) {
                int day = rnd.nextInt(14);
                // weight toward recent days -> upward trend
                if (rnd.nextInt(3) == 0) day = rnd.nextInt(5);
                LocalDateTime at = LocalDateTime.now().minusDays(day).withHour(8 + rnd.nextInt(13)).withMinute(rnd.nextInt(60));
                int items = 1 + rnd.nextInt(4);
                int[] pid = new int[items]; int[] qty = new int[items]; double total = 0;
                for (int k = 0; k < items; k++) {
                    pid[k] = rnd.nextInt(PRODUCTS.length); qty[k] = 1 + rnd.nextInt(3);
                    total += (Double) PRODUCTS[pid[k]][2] * qty[k];
                }
                o.setInt(1, 2 + rnd.nextInt(CUSTOMERS.length)); o.setDouble(2, Math.round(total * 100) / 100.0);
                o.setString(3, pay[rnd.nextInt(3)]); o.setString(4, day == 0 ? "PROCESSING" : st[rnd.nextInt(st.length)]);
                o.setTimestamp(5, Timestamp.valueOf(at)); o.executeUpdate();
                var keys = o.getGeneratedKeys(); keys.next(); int oid = keys.getInt(1);
                for (int k = 0; k < items; k++) {
                    oi.setInt(1, oid); oi.setInt(2, pid[k] + 1); oi.setString(3, (String) PRODUCTS[pid[k]][1]);
                    oi.setDouble(4, (Double) PRODUCTS[pid[k]][2]); oi.setInt(5, qty[k]); oi.executeUpdate();
                }
            }
        }
    }
}
