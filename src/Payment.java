// Simulated methods only. No financial information is collected.
public interface Payment {
    String processPayment(long amount);
    static Payment select(String choice) {
        return switch (choice) {
            case "cash" -> new CashOnDelivery();
            case "card" -> new DemoCard();
            default -> throw new IllegalArgumentException("Choose a payment method.");
        };
    }
}
