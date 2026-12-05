package com.proyojon.shop.data;

import com.proyojon.shop.data.Models.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** All SQL lives here. Every statement is parameterised. */
public final class Repo {
    private Repo() {}

    public static final int LOW_STOCK = 10;

    private static RuntimeException wrap(SQLException e) { return new IllegalStateException(e.getMessage(), e); }

    private static User user(ResultSet r) throws SQLException {
        Timestamp t = r.getTimestamp("created_at");
        return new User(r.getInt("id"), r.getString("username"), r.getString("full_name"), r.getString("email"),
                r.getString("role"), t == null ? null : t.toLocalDateTime());
    }

    // =========================================================== users
    public static final class Users {
        public static Optional<User> login(String username, String password, boolean admin) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(
                    "SELECT * FROM users WHERE LOWER(username)=LOWER(?) AND role=?")) {
                p.setString(1, username.trim()); p.setString(2, admin ? "ADMIN" : "CUSTOMER");
                ResultSet r = p.executeQuery();
                if (r.next() && Security.verify(password, r.getString("pass_hash"))) return Optional.of(user(r));
                return Optional.empty();
            } catch (SQLException e) { throw wrap(e); }
        }

        /** @return null on success, otherwise a human readable error. */
        public static String register(String username, String password, String fullName, String email) {
            try (Connection c = Db.get(); PreparedStatement chk = c.prepareStatement("SELECT 1 FROM users WHERE LOWER(username)=LOWER(?)")) {
                chk.setString(1, username.trim());
                if (chk.executeQuery().next()) return "That username is already taken.";
            } catch (SQLException e) { throw wrap(e); }
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(
                    "INSERT INTO users(username,pass_hash,role,full_name,email) VALUES (?,?,'CUSTOMER',?,?)")) {
                p.setString(1, username.trim()); p.setString(2, Security.hash(password));
                p.setString(3, fullName.trim()); p.setString(4, email.trim());
                p.executeUpdate();
                return null;
            } catch (SQLException e) {
                if (e.getErrorCode() == 23505) return "That username is already taken.";
                throw wrap(e);
            }
        }

        public static boolean changePassword(int userId, String oldPass, String newPass) {
            try (Connection c = Db.get()) {
                PreparedStatement q = c.prepareStatement("SELECT pass_hash FROM users WHERE id=?");
                q.setInt(1, userId);
                ResultSet r = q.executeQuery();
                if (!r.next() || !Security.verify(oldPass, r.getString(1))) return false;
                PreparedStatement u = c.prepareStatement("UPDATE users SET pass_hash=? WHERE id=?");
                u.setString(1, Security.hash(newPass)); u.setInt(2, userId);
                return u.executeUpdate() > 0;
            } catch (SQLException e) { throw wrap(e); }
        }

        public static List<CustomerRow> customers() {
            try (Connection c = Db.get(); Statement s = c.createStatement()) {
                ResultSet r = s.executeQuery("""
                    SELECT u.*, COUNT(o.id) n, COALESCE(SUM(o.total),0) spent FROM users u
                    LEFT JOIN orders o ON o.user_id=u.id WHERE u.role='CUSTOMER' GROUP BY u.id ORDER BY spent DESC""");
                List<CustomerRow> out = new ArrayList<>();
                while (r.next()) out.add(new CustomerRow(user(r), r.getInt("n"), r.getDouble("spent")));
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }
    }

    // =========================================================== catalog
    public static final class Catalog {
        private static final String SELECT = """
            SELECT p.*, c.name cname, c.icon cicon FROM products p JOIN categories c ON c.id=p.category_id""" + " ";

        private static Product product(ResultSet r) throws SQLException {
            return new Product(r.getInt("id"), r.getString("name"), r.getInt("category_id"), r.getString("cname"),
                    r.getString("cicon"), r.getDouble("price"), r.getInt("stock"), r.getString("sku"), r.getString("description"));
        }

        public static List<Category> categories() {
            try (Connection c = Db.get(); Statement s = c.createStatement()) {
                ResultSet r = s.executeQuery("SELECT * FROM categories ORDER BY id");
                List<Category> out = new ArrayList<>();
                while (r.next()) out.add(new Category(r.getInt("id"), r.getString("name"), r.getString("icon")));
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }

        /** @param categoryId 0 = all; @param sort one of name|price_asc|price_desc|stock */
        public static List<Product> search(int categoryId, String text, String sort) {
            String order = switch (sort == null ? "" : sort) {
                case "price_asc" -> "p.price ASC"; case "price_desc" -> "p.price DESC";
                case "stock" -> "p.stock ASC"; default -> "p.name ASC";
            };
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(SELECT
                    + "WHERE (?=0 OR p.category_id=?) AND (LOWER(p.name) LIKE ? OR LOWER(p.sku) LIKE ?) ORDER BY " + order)) {
                String like = "%" + (text == null ? "" : text.trim().toLowerCase()) + "%";
                p.setInt(1, categoryId); p.setInt(2, categoryId); p.setString(3, like); p.setString(4, like);
                ResultSet r = p.executeQuery();
                List<Product> out = new ArrayList<>();
                while (r.next()) out.add(product(r));
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }

        public static void save(Product pr) {
            boolean isNew = pr.id() == 0;
            String sql = isNew
                    ? "INSERT INTO products(name,category_id,price,stock,sku,description) VALUES (?,?,?,?,?,?)"
                    : "UPDATE products SET name=?,category_id=?,price=?,stock=?,sku=?,description=? WHERE id=?";
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, pr.name()); p.setInt(2, pr.categoryId()); p.setDouble(3, pr.price());
                p.setInt(4, pr.stock()); p.setString(5, pr.sku()); p.setString(6, pr.description());
                if (!isNew) p.setInt(7, pr.id());
                p.executeUpdate();
            } catch (SQLException e) { throw wrap(e); }
        }

        public static void delete(int id) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement("DELETE FROM products WHERE id=?")) {
                p.setInt(1, id); p.executeUpdate();
            } catch (SQLException e) { throw wrap(e); }
        }
    }

    // =========================================================== cart
    public static final class Cart {
        public static List<CartLine> lines(int userId) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(Catalog.SELECT
                    + "JOIN cart_items ci ON ci.product_id=p.id WHERE ci.user_id=? ORDER BY p.name")) {
                // qty comes from a second lookup to keep Catalog.product() reusable
                p.setInt(1, userId);
                ResultSet r = p.executeQuery();
                List<Product> prods = new ArrayList<>();
                while (r.next()) prods.add(Catalog.product(r));
                List<CartLine> out = new ArrayList<>();
                PreparedStatement q = c.prepareStatement("SELECT qty FROM cart_items WHERE user_id=? AND product_id=?");
                for (Product pr : prods) {
                    q.setInt(1, userId); q.setInt(2, pr.id());
                    ResultSet qr = q.executeQuery();
                    if (qr.next()) out.add(new CartLine(pr, qr.getInt(1)));
                }
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }

        public static int count(int userId) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(
                    "SELECT COALESCE(SUM(qty),0) FROM cart_items WHERE user_id=?")) {
                p.setInt(1, userId); ResultSet r = p.executeQuery(); r.next(); return r.getInt(1);
            } catch (SQLException e) { throw wrap(e); }
        }

        /** Adds qty, capped by stock. @return false if nothing could be added. */
        public static boolean add(int userId, int productId, int qty) {
            try (Connection c = Db.get()) {
                PreparedStatement s = c.prepareStatement("SELECT stock FROM products WHERE id=?");
                s.setInt(1, productId); ResultSet r = s.executeQuery();
                if (!r.next()) return false;
                int stock = r.getInt(1);
                PreparedStatement g = c.prepareStatement("SELECT qty FROM cart_items WHERE user_id=? AND product_id=?");
                g.setInt(1, userId); g.setInt(2, productId); ResultSet gr = g.executeQuery();
                int have = gr.next() ? gr.getInt(1) : 0;
                int want = Math.min(stock, have + qty);
                if (want <= have) return false;
                setQty(c, userId, productId, want);
                return true;
            } catch (SQLException e) { throw wrap(e); }
        }

        public static void setQty(int userId, int productId, int qty) {
            try (Connection c = Db.get()) { setQty(c, userId, productId, qty); } catch (SQLException e) { throw wrap(e); }
        }

        private static void setQty(Connection c, int userId, int productId, int qty) throws SQLException {
            if (qty <= 0) {
                PreparedStatement d = c.prepareStatement("DELETE FROM cart_items WHERE user_id=? AND product_id=?");
                d.setInt(1, userId); d.setInt(2, productId); d.executeUpdate();
                return;
            }
            PreparedStatement m = c.prepareStatement("MERGE INTO cart_items(user_id,product_id,qty) KEY(user_id,product_id) VALUES (?,?,?)");
            m.setInt(1, userId); m.setInt(2, productId); m.setInt(3, qty); m.executeUpdate();
        }
    }

    // =========================================================== orders
    public static final class Orders {
        public static final String[] STATUSES = {"PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};

        private static OrderRow row(ResultSet r) throws SQLException {
            return new OrderRow(r.getInt("id"), r.getInt("user_id"), r.getString("cust"), r.getDouble("total"),
                    r.getString("payment"), r.getString("status"), r.getTimestamp("created_at").toLocalDateTime(), r.getInt("n"));
        }

        private static final String LIST = """
            SELECT o.*, COALESCE(NULLIF(u.full_name,''),u.username) cust,
                   (SELECT COALESCE(SUM(qty),0) FROM order_items i WHERE i.order_id=o.id) n
            FROM orders o JOIN users u ON u.id=o.user_id""" + " ";

        /** @param userId 0 for every customer */
        public static List<OrderRow> list(int userId) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(
                    LIST + "WHERE (?=0 OR o.user_id=?) ORDER BY o.created_at DESC, o.id DESC")) {
                p.setInt(1, userId); p.setInt(2, userId);
                ResultSet r = p.executeQuery();
                List<OrderRow> out = new ArrayList<>();
                while (r.next()) out.add(row(r));
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }

        public static List<OrderItem> items(int orderId) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(
                    "SELECT name,price,qty FROM order_items WHERE order_id=? ORDER BY id")) {
                p.setInt(1, orderId); ResultSet r = p.executeQuery();
                List<OrderItem> out = new ArrayList<>();
                while (r.next()) out.add(new OrderItem(r.getString(1), r.getDouble(2), r.getInt(3)));
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }

        public static void setStatus(int orderId, String status) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement("UPDATE orders SET status=? WHERE id=?")) {
                p.setString(1, status); p.setInt(2, orderId); p.executeUpdate();
            } catch (SQLException e) { throw wrap(e); }
        }

        /** Atomic checkout: decrement stock, write order, empty cart - or roll everything back. */
        public static int checkout(int userId, String payment, double grandTotal) {
            try (Connection c = Db.get()) {
                c.setAutoCommit(false);
                try {
                    List<CartLine> lines = Cart.lines(userId);
                    if (lines.isEmpty()) throw new IllegalStateException("Your cart is empty.");
                    PreparedStatement dec = c.prepareStatement("UPDATE products SET stock=stock-? WHERE id=? AND stock>=?");
                    for (CartLine l : lines) {
                        dec.setInt(1, l.qty()); dec.setInt(2, l.product().id()); dec.setInt(3, l.qty());
                        if (dec.executeUpdate() == 0)
                            throw new IllegalStateException("Not enough stock for " + l.product().name() + ".");
                    }
                    PreparedStatement o = c.prepareStatement(
                            "INSERT INTO orders(user_id,total,payment,status,created_at) VALUES (?,?,?,'PROCESSING',CURRENT_TIMESTAMP)",
                            Statement.RETURN_GENERATED_KEYS);
                    o.setInt(1, userId); o.setDouble(2, grandTotal); o.setString(3, payment); o.executeUpdate();
                    ResultSet k = o.getGeneratedKeys(); k.next(); int id = k.getInt(1);
                    PreparedStatement oi = c.prepareStatement(
                            "INSERT INTO order_items(order_id,product_id,name,price,qty) VALUES (?,?,?,?,?)");
                    for (CartLine l : lines) {
                        oi.setInt(1, id); oi.setInt(2, l.product().id()); oi.setString(3, l.product().name());
                        oi.setDouble(4, l.product().price()); oi.setInt(5, l.qty()); oi.executeUpdate();
                    }
                    PreparedStatement clr = c.prepareStatement("DELETE FROM cart_items WHERE user_id=?");
                    clr.setInt(1, userId); clr.executeUpdate();
                    c.commit();
                    return id;
                } catch (RuntimeException | SQLException e) {
                    c.rollback();
                    throw e;
                }
            } catch (SQLException e) { throw wrap(e); }
        }
    }

    // =========================================================== analytics
    public static final class Stats {
        public static Kpis kpis() {
            try (Connection c = Db.get(); Statement s = c.createStatement()) {
                ResultSet r = s.executeQuery("""
                    SELECT (SELECT COALESCE(SUM(total),0) FROM orders WHERE status<>'CANCELLED'),
                           (SELECT COUNT(*) FROM orders), (SELECT COUNT(*) FROM users WHERE role='CUSTOMER'),
                           (SELECT COUNT(*) FROM products), (SELECT COUNT(*) FROM products WHERE stock<=""" + LOW_STOCK + ")");
                r.next();
                return new Kpis(r.getDouble(1), r.getInt(2), r.getInt(3), r.getInt(4), r.getInt(5));
            } catch (SQLException e) { throw wrap(e); }
        }

        /** Revenue per day for the last {@code days} days, oldest first, zero-filled. */
        public static List<NamedValue> revenueByDay(int days) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement("""
                    SELECT CAST(created_at AS DATE) d, SUM(total) FROM orders
                    WHERE status<>'CANCELLED' AND created_at >= ? GROUP BY d""")) {
                LocalDate from = LocalDate.now().minusDays(days - 1L);
                p.setDate(1, java.sql.Date.valueOf(from));
                Map<LocalDate, Double> m = new HashMap<>();
                ResultSet r = p.executeQuery();
                while (r.next()) m.put(r.getDate(1).toLocalDate(), r.getDouble(2));
                List<NamedValue> out = new ArrayList<>();
                for (int i = 0; i < days; i++) {
                    LocalDate d = from.plusDays(i);
                    out.add(new NamedValue(d.getMonthValue() + "/" + d.getDayOfMonth(), m.getOrDefault(d, 0.0)));
                }
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }

        public static List<NamedValue> salesByCategory() {
            return named("""
                SELECT c.name, SUM(i.price*i.qty) v FROM order_items i JOIN products p ON p.id=i.product_id
                JOIN categories c ON c.id=p.category_id JOIN orders o ON o.id=i.order_id
                WHERE o.status<>'CANCELLED' GROUP BY c.name ORDER BY v DESC""");
        }

        public static List<NamedValue> topProducts(int n) {
            return named("""
                SELECT i.name, SUM(i.qty) v FROM order_items i JOIN orders o ON o.id=i.order_id
                WHERE o.status<>'CANCELLED' GROUP BY i.name ORDER BY v DESC LIMIT """.stripTrailing() + " " + n);
        }

        public static List<Product> lowStock(int n) {
            try (Connection c = Db.get(); PreparedStatement p = c.prepareStatement(
                    Catalog.SELECT + "WHERE p.stock<=? ORDER BY p.stock ASC LIMIT " + n)) {
                p.setInt(1, LOW_STOCK); ResultSet r = p.executeQuery();
                List<Product> out = new ArrayList<>();
                while (r.next()) out.add(Catalog.product(r));
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }

        private static List<NamedValue> named(String sql) {
            try (Connection c = Db.get(); Statement s = c.createStatement()) {
                ResultSet r = s.executeQuery(sql);
                List<NamedValue> out = new ArrayList<>();
                while (r.next()) out.add(new NamedValue(r.getString(1), r.getDouble(2)));
                return out;
            } catch (SQLException e) { throw wrap(e); }
        }
    }
}
