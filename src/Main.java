import com.sun.net.httpserver.*;
import java.net.*;
import java.io.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

// One local classroom session. Requests are serialized to keep checkout atomic.
public final class Main {
    private final Store store = new Store();
    private final String token = UUID.randomUUID().toString();
    private String message = "";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", new Main()::handle);
        server.start();
        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
        System.out.println("Open " + url + " in your browser. Press Ctrl+C to stop.");
        try { java.awt.Desktop.getDesktop().browse(URI.create(url)); }
        catch (Exception ignored) { /* Manual URL above works without Desktop. */ }
    }
    private synchronized void handle(HttpExchange ex) throws IOException {
        try (ex) {
            String page = ex.getRequestURI().getPath();
            if (!List.of("/", "/bag", "/orders", "/admin").contains(page)) {
                ex.sendResponseHeaders(404, -1);
                return;
            }
            ex.getResponseHeaders().set("Cache-Control", "no-store");
            ex.getResponseHeaders().set("X-Frame-Options", "DENY");
            if ("POST".equals(ex.getRequestMethod())) {
                Map<String,String> f = new HashMap<>();
                try {
                    String data = new String(ex.getRequestBody().readNBytes(8192), UTF_8);
                    for (String pair : data.split("&")) {
                        String[] kv = pair.split("=", 2);
                        if (kv.length == 2) f.put(kv[0], URLDecoder.decode(kv[1], UTF_8));
                    }
                    if (!token.equals(f.get("token"))) throw new IllegalArgumentException("Refresh the page.");
                    message = act(f);
                    if ("checkout".equals(f.get("action"))) page = "/orders";
                } catch (IllegalArgumentException e) { message = e.getMessage(); }
                ex.getResponseHeaders().set("Location", page);
                ex.sendResponseHeaders(303, -1);
                return;
            }
            String html = new Views(store).render(page, message).replace("method=post>", "method=post><input type=hidden name=token value="+token+">");
            message = "";
            byte[] bytes = html.getBytes(UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
        }
    }
    private String act(Map<String,String> f) {
        int id = Integer.parseInt(f.getOrDefault("id", "0"));
        String name = f.getOrDefault("name", "");
        return switch (f.getOrDefault("action", "")) {
            case "buy" -> { store.bag.add(store.product(id)); yield "Added to your bag."; }
            case "set" -> { store.bag.set(store.product(id), Integer.parseInt(f.get("qty"))); yield "Bag updated."; }
            case "checkout" -> { store.checkout(f.getOrDefault("method",""), f.getOrDefault("coupon","")); yield "Order placed."; }
            case "cancel" -> { store.order(id).cancel(); yield "Order cancelled and stock restored."; }
            case "advance" -> { store.order(id).advance(); yield "Order updated."; }
            case "delete" -> { store.remove(id); yield "Product removed."; }
            case "save" -> {
                int price = Integer.parseInt(f.get("price")), stock = Integer.parseInt(f.get("stock"));
                if (id == 0) store.add(f.getOrDefault("type",""), name, price, stock);
                else store.product(id).edit(name, price, stock);
                yield "Inventory saved.";
            }
            default -> throw new IllegalArgumentException("Unknown action.");
        };
    }
}
