public class CardPayment implements Payment {
    private String cardHolder;
    private String cardNumber;

    public CardPayment(String cardHolder, String cardNumber) {
        this.cardHolder = cardHolder;
        this.cardNumber = cardNumber;
    }

    @Override
    public void pay(double amount) {
        System.out.println("Paid Rs. " + String.format("%.2f", amount) + " by Card (" + cardHolder + ")");
    }

    @Override
    public String getMode() {
        return "Card Payment";
    }
}