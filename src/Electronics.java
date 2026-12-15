public final class Electronics extends Product {
    public Electronics(int id, String name, int price, int stock) {
        super(id, name, price, stock);
    }
    @Override public int discountPercent() { return 10; }
}
