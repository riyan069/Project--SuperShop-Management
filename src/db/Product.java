package db;

public class Product {
    public int product_id;
    public String product_name;
    public String category;
    public double price;
    public int quantity;
    public Product(int product_id, String product_name, String category, double price, int quantity) {
        this.product_id = product_id;
        this.product_name = product_name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }
}
