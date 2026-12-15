// Prices are whole Pakistani rupees. Round each unit discount to the nearest rupee.
public abstract class Product {
    private final int id;
    private String name;
    private int price, stock;

    protected Product(int id, String name, int price, int stock) {
        this.id = id;
        edit(name, price, stock);
    }
    public final void edit(String name, int price, int stock) {
        if (name.isBlank() || name.length() > 60 || price < 1 || price > 1000000
                || stock < 0 || stock > 10000)
            throw new IllegalArgumentException("Check name, price and stock limits.");
        this.name = name.strip();
        this.price = price;
        this.stock = stock;
    }
    public int id() { return id; }
    public String name() { return name; }
    public int price() { return price; }
    public int stock() { return stock; }
    public abstract int discountPercent();
    public int salePrice() { return price - (price * discountPercent() + 50) / 100; }
    public void check(int quantity) {
        if (quantity < 1 || quantity > stock)
            throw new IllegalArgumentException(name + " has " + stock + " available. Check your bag.");
    }
    public void sell(int quantity) { check(quantity); stock -= quantity; }
    public void restore(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Invalid quantity.");
        stock = Math.addExact(stock, quantity);
    }
}
