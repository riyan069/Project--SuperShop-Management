package com.proyojon.shop.data;

import java.time.LocalDateTime;

/** Plain immutable data carriers shared by the data and UI layers. */
public final class Models {
    private Models() {}

    public record User(int id, String username, String fullName, String email, String role, LocalDateTime createdAt) {
        public boolean isAdmin() { return "ADMIN".equals(role); }
        public String displayName() { return fullName == null || fullName.isBlank() ? username : fullName; }
    }

    public record Category(int id, String name, String icon) {
        @Override public String toString() { return name; }
    }

    public record Product(int id, String name, int categoryId, String categoryName, String categoryIcon,
                          double price, int stock, String sku, String description) {}

    public record CartLine(Product product, int qty) {
        public double total() { return product.price() * qty; }
    }

    public record OrderRow(int id, int userId, String customer, double total, String payment, String status,
                           LocalDateTime createdAt, int itemCount) {}

    public record OrderItem(String name, double price, int qty) {}

    public record CustomerRow(User user, int orders, double spent) {}

    public record Kpis(double revenue, int orders, int customers, int products, int lowStock) {}

    public record NamedValue(String name, double value) {}
}
