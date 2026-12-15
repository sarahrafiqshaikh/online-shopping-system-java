import java.util.*;

public final class Order {
    public enum Status { Placed, Shipped, Delivered, Cancelled }
    // Snapshot the display values so later catalog edits cannot rewrite a receipt.
    public record Line(Product source, String name, int units, long subtotal) {}
    private final List<Line> lines;
    private Status status = Status.Placed;
    public final int id;
    public final long total;
    public final String receipt;
    Order(int id, Collection<ShoppingCart.Item> items, long total, String receipt) {
        this.id = id;
        this.total = total;
        this.receipt = receipt;
        lines = items.stream().map(i -> new Line(i.product(), i.product().name(),
                i.quantity(), i.subtotal())).toList();
    }
    public Status status() { return status; }
    public List<Line> lines() { return lines; }
    public void cancel() {
        if (status != Status.Placed) throw new IllegalArgumentException("Only new orders can be cancelled.");
        for (Line line : lines) line.source().restore(line.units());
        status = Status.Cancelled;
    }
    public void advance() {
        status = switch (status) {
            case Placed -> Status.Shipped;
            case Shipped -> Status.Delivered;
            default -> throw new IllegalArgumentException("Order already closed.");
        };
    }
}
