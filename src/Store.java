import java.util.*;

public final class Store {
    private final Map<Integer, Product> catalog = new LinkedHashMap<>();
    private final List<Order> orders = new ArrayList<>();
    private int nextId = 1;
    public final ShoppingCart bag = new ShoppingCart();

    public Store() {
        add("Electronics", "Studio headphones", 8000, 8);
        add("Clothing", "Cotton crewneck", 2500, 12);
        add("Book", "The Art of Code", 1600, 5);
        add("Electronics", "Pocket camera", 24000, 4);
        add("Clothing", "Everyday sneakers", 5000, 9);
        add("Book", "Design in Motion", 2200, 6);
    }
    public void add(String type, String name, int price, int stock) {
        Product p = switch (type) {
            case "Electronics" -> new Electronics(nextId, name, price, stock);
            case "Clothing" -> new Clothing(nextId, name, price, stock);
            case "Book" -> new Book(nextId, name, price, stock);
            default -> throw new IllegalArgumentException("Unknown category.");
        };
        catalog.put(nextId++, p);
    }
    public Product product(int id) {
        if (!catalog.containsKey(id)) throw new IllegalArgumentException("Product no longer available.");
        return catalog.get(id);
    }
    public void remove(int id) {
        for (Order order : orders)
            if (order.status() == Order.Status.Placed && order.lines().stream().anyMatch(l -> l.source().id() == id))
                throw new IllegalArgumentException("Ship or cancel the pending order first.");
        bag.set(product(id), 0);
        catalog.remove(id);
    }
    public Collection<Product> products() { return List.copyOf(catalog.values()); }
    public List<Order> orders() { return List.copyOf(orders); }
    public void checkout(String method, String coupon) {
        orders.add(0, bag.checkout(1001 + orders.size(), Payment.select(method), coupon));
    }
    public Order order(int id) {
        return orders.stream().filter(o -> o.id == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown order."));
    }
}
