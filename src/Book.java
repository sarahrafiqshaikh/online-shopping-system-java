public final class Book extends Product {
    public Book(int id, String name, int price, int stock) {
        super(id, name, price, stock);
    }
    @Override public int discountPercent() { return 5; }
}
