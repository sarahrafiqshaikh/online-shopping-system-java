public final class CashOnDelivery implements Payment {
    public String processPayment(long amount) { return "Collect Rs " + amount + " on delivery"; }
}
