public class Grocery extends Product {
    private String expiryDate;

    public Grocery(String id, String name, double price, int stock, String expiryDate) {
        super(id, name, price, stock);
        this.expiryDate = expiryDate;
    }

    @Override
    public String getCategory() {
        return "Grocery";
    }

    @Override
    public String getExtraInfo() {
        return "Exp: " + expiryDate;
    }

    @Override
    public String getRawExtraValue() {
        return expiryDate;
    }

    @Override
    public double getDiscountPercent() {
        return 5.0;
    }
}