public class ShopTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    static void rejects(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected a rejected operation");
    }
    public static void main(String[] args) {
        Store s = new Store();
        Product a = s.product(1), b = s.product(2);
        check(a.salePrice()==7200 && b.salePrice()==2000 && s.product(3).salePrice()==1520);
        rejects(() -> s.checkout("cash",""));
        rejects(() -> s.bag.add(a, 9));
        s.bag.add(a);
        s.bag.add(b, 2);
        rejects(() -> s.checkout("card","bad"));
        b.edit("Shirt", 2500, 1);
        rejects(() -> s.checkout("cash",""));
        check(a.stock()==8 && s.orders().isEmpty() && s.bag.subtotal()==11200);
        b.edit("Shirt",2500,12);
        s.checkout("card","save10");
        Order o = s.order(1001);
        check(o.total==10080 && a.stock()==7 && b.stock()==10 && s.bag.items().isEmpty());
        rejects(() -> s.remove(1));
        a.edit("Updated",9000,7);
        check(o.lines().get(0).subtotal()==7200 && o.lines().get(0).name().equals("Studio headphones"));
        o.cancel();
        rejects(o::cancel);
        check(a.stock()==8 && b.stock()==12);
        s.bag.add(b);
        s.checkout("cash","");
        Order second = s.order(1002);
        check(second.receipt.contains("2000"));
        second.advance();
        rejects(second::cancel);
        second.advance();
        check(second.status()==Order.Status.Delivered);
        rejects(second::advance);
        s.remove(1);
        rejects(() -> s.product(1));
        System.out.println("All shopping tests passed.");
    }
}
