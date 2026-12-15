import java.util.*;

public final class ShoppingCart {
    public record Item(Product product, int quantity) {
        public long subtotal() { return (long) product.salePrice() * quantity; }
    }
    private final Map<Integer, Item> items = new LinkedHashMap<>();
    public Collection<Item> items() { return List.copyOf(items.values()); }
    public void add(Product product) { add(product, 1); }
    public void add(Product product, int count) {
        if (count < 1) throw new IllegalArgumentException("Enter a positive quantity.");
        Item old = items.get(product.id());
        set(product, Math.addExact(count, old == null ? 0 : old.quantity()));
    }
    public void set(Product product, int quantity) {
        if (quantity == 0) { items.remove(product.id()); return; }
        product.check(quantity);
        items.put(product.id(), new Item(product, quantity));
    }
    public long subtotal() { return items.values().stream().mapToLong(Item::subtotal).sum(); }
    public Order checkout(int id, Payment payment, String coupon) {
        if (items.isEmpty()) throw new IllegalArgumentException("Your bag is empty.");
        if (!coupon.isBlank() && !coupon.strip().equalsIgnoreCase("SAVE10"))
            throw new IllegalArgumentException("Unknown coupon. Try SAVE10.");
        // Recheck every line before changing any stock.
        for (Item i : items.values()) i.product().check(i.quantity());
        long total = subtotal() - (coupon.isBlank() ? 0 : (subtotal() + 5) / 10);
        String receipt = payment.processPayment(total);
        Order order = new Order(id, items(), total, receipt);
        for (Item i : items.values()) i.product().sell(i.quantity());
        items.clear();
        return order;
    }
}
