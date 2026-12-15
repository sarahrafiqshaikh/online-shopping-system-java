public final class Clothing extends Product {
    public Clothing(int id, String name, int price, int stock) {
        super(id, name, price, stock);
    }
    @Override public int discountPercent() { return 20; }
}
