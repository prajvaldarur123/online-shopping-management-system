public class CashOnDelivery implements Payment {
    private String address;

    public CashOnDelivery(String address) {
        this.address = address;
    }

    @Override
    public void pay(double amount) {
        System.out.println("Cash on Delivery confirmed for Rs. " + String.format("%.2f", amount));
        System.out.println("Delivery Address: " + address);
    }

    @Override
    public String getMode() {
        return "Cash on Delivery";
    }
}