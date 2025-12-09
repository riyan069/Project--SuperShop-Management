package db;

public class CartItem {
    public int id;
    public String name;
    public int qty;
    public double price;
    public double total;

    public CartItem(int id, String name, int qty, double price, double total) {
        this.id = id;
        this.name = name;
        this.qty = qty;
        this.price = price;
        this.total = total;
    }
}
