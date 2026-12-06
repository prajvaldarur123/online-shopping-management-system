public class UpiPayment implements Payment {
    private String upiId;

    public UpiPayment(String upiId) {
        this.upiId = upiId;
    }

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs. " + String.format("%.2f", amount) + " via UPI (" + upiId + ")");
    }

    @Override
    public String getMode() {
        return "UPI Payment";
    }
}