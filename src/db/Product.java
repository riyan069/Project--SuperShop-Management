package db;

public class Product {
    public int productId;
    public String productName;
    public String category;
    public double price;
    public int quantity;
    public Product(int productId, String productName, String category, double price, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }
}
