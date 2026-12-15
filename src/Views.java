import java.util.*;
import java.io.*;
import static java.nio.charset.StandardCharsets.UTF_8;

final class Views {
    private final Store store;
    private final StringBuilder out = new StringBuilder();
    Views(Store store) { this.store = store; }
    private void write(String html) { out.append(html); }
    private String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("'","&#39;");
    }
    private String money(long n) { return String.format(Locale.US,"Rs %,d", n); }
    private String form(int id) { return "<form method=post><input type=hidden name=id value="+id+">"; }
    private String button(String action, String label) {
        return "<button name=action value="+action+">"+label+"</button></form>";
    }
    String render(String page, String message) throws IOException {
        int count = store.bag.items().stream().mapToInt(ShoppingCart.Item::quantity).sum();
        try (InputStream css = Views.class.getResourceAsStream("/style.css")) {
            write("<!doctype html><html lang=en><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'><title>Parcel | Java Shop</title><style>"
                    +new String(css.readAllBytes(), UTF_8)+"</style><body><main><nav><strong>◩ Parcel</strong>");
        }
        String[] urls = {"/","/bag","/orders","/admin"}, labels = {"Shop","Bag ("+count+")","Orders","Admin"};
        for (int i=0; i<urls.length; i++)
            write("<a href='"+urls[i]+"' class='"+(urls[i].equals(page)?"active":"")+"'>"+labels[i]+"</a>");
        write("</nav>");
        if (!message.isEmpty()) write("<aside role=status>"+escape(message)+"</aside>");
        switch (page) {
            case "/bag" -> bag();
            case "/orders" -> orders(false);
            case "/admin" -> admin();
            default -> shop();
        }
        write("<footer>Java OOP demonstration · Local session · Simulated payments</footer></main></body></html>");
        return out.toString();
    }
    private void shop() {
        write("""
            <h1>Shop the collection</h1>
            <div class=filters><input id=query type=search placeholder="Search products" aria-label="Search products">
            <select id=category aria-label="Category"><option value="">All categories</option><option>Electronics</option><option>Clothing</option><option>Book</option></select>
            <input id=limit type=number min=0 placeholder="Max price (Rs)" aria-label="Maximum price"></div>
            <section>
            """);
        String[] icons = {"🎧","👕","📘","📷","👟","📙"};
        for (Product p : store.products()) {
            String type = p.getClass().getSimpleName();
            String icon = p.id() <= icons.length ? icons[p.id()-1] : "📦";
            write("<article data-type="+type+" data-price="+p.salePrice()+"><div class='art "+type+"'><b>"+p.discountPercent()+"% off</b>"+icon+"</div>"
                    +"<small>"+type+" · "+p.stock()+" in stock</small><h2>"+escape(p.name())+"</h2><div class=row><div><strong>"
                    +money(p.salePrice())+"</strong> <s>"+money(p.price())+"</s></div>"
                    +(p.stock()>0 ? form(p.id())+button("buy","+ Add") : "Sold out")+"</div></article>");
        }
        write("""
            </section><p id=empty>No matching products.</p>
            <script>
            const [search,category,limit]=document.querySelectorAll('.filters > *');
            function filter(){
              let count=0;
              for(const card of document.querySelectorAll('article')){
                card.hidden=!(card.querySelector('h2').textContent.toLowerCase().includes(search.value.toLowerCase())
                  && (!category.value || card.dataset.type===category.value)
                  && (!limit.value || +card.dataset.price<=+limit.value));
                if(!card.hidden) count++;
              }
              document.querySelector('#empty').hidden=count>0;
            }
            document.querySelector('.filters').oninput=filter;
            filter();
            </script>
            """);
    }
    private void bag() {
        write("<h1>Your bag</h1>");
        if (store.bag.items().isEmpty()) { write("Your bag is empty. <a href='/'>Browse the collection</a>"); return; }
        for (ShoppingCart.Item item : store.bag.items()) {
            Product p = item.product();
            write("<article class=row><strong>"+escape(p.name())+"</strong>"+money(p.salePrice())+" each"
                    +form(p.id())+"<label>Qty <input name=qty type=number min=0 required value="+item.quantity()+"></label> "
                    +button("set","Update")+form(p.id())+"<input type=hidden name=qty value=0>"+button("set","Remove")
                    +"<strong>"+money(item.subtotal())+"</strong></article>");
        }
        long sum = store.bag.subtotal();
        write("<article><h2>Subtotal · "+money(sum)+"</h2><p>Use SAVE10 to pay "+money(sum-(sum+5)/10)+" after 10% off.</p>"
                +form(0)+"<input name=coupon placeholder='Optional coupon' aria-label=Coupon> <select name=method aria-label=Payment>"
                +"<option value=cash>Cash on delivery</option><option value=card>Demo card</option></select> "
                +button("checkout","Place demo order")+"</article>");
    }
    private void orders(boolean admin) {
        write(admin?"<h2>Manage orders</h2>":"<h1>Your orders</h1>");
        if (store.orders().isEmpty()) write("<p>No orders yet.</p>");
        for (Order order : store.orders()) {
            write("<article><div class=row><strong>#"+order.id+" · "+order.status()+"</strong>"+money(order.total)+"</div>");
            long subtotal = 0;
            for (Order.Line line : order.lines()) {
                write("<p>"+line.units()+" × "+escape(line.name())+" · "+money(line.subtotal())+"</p>");
                subtotal += line.subtotal();
            }
            if (subtotal > order.total) write("<p>Coupon savings · "+money(subtotal-order.total)+"</p>");
            if (order.status()!=Order.Status.Cancelled) write("<p>"+order.receipt+"</p>");
            if (order.status()==Order.Status.Placed)
                write(form(order.id)+(admin?button("advance","Ship order"):button("cancel","Cancel order")));
            if (admin && order.status()==Order.Status.Shipped) write(form(order.id)+button("advance","Mark delivered"));
            write("</article>");
        }
    }
    private void admin() {
        long sales = store.orders().stream().filter(o -> o.status()==Order.Status.Delivered).mapToLong(o -> o.total).sum();
        write("<h1>Store admin</h1><aside>Delivered sales · "+money(sales)+"</aside>");
        orders(true);
        write("<h2>Inventory</h2>");
        editor(null);
        for (Product p : store.products()) editor(p);
    }
    private void editor(Product p) {
        int id = p==null?0:p.id();
        write("<article>"+form(id)+"<div class=row>"+(p==null?"<select aria-label=Category name=type><option>Electronics</option><option>Book</option><option>Clothing</option></select>":p.getClass().getSimpleName())
                +"<label>Name <input required maxlength=60 name=name value='"+(p==null?"":escape(p.name()))+"'></label>"
                +"<label>Price <input required name=price type=number min=1 max=1000000 value="+(p==null?1000:p.price())+"></label>"
                +"<label>Stock <input required name=stock type=number min=0 max=10000 value="+(p==null?1:p.stock())+"></label>"
                +(id==0?"":"<button name=action value=delete formnovalidate onclick=\"return confirm('Remove this product and its bag entry?')\">Delete</button>")
                +"<button name=action value=save>"+(id==0?"Add product":"Save")+"</button></div></form></article>");
    }
}
