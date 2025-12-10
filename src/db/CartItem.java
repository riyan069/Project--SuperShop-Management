package db;

public class CartItem {
    public int cart_id;
    public String product_name;
    public int quantity;
    public double price;
    public double total_price;

    public CartItem(int cart_id, String product_name, int quantity, double price, double total_price) {
        this.cart_id = cart_id;
        this.product_name = product_name;
        this.quantity = quantity;
        this.price = price;
        this.total_price = total_price;
    }
}
