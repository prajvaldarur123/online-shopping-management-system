public class Electronics extends Product {
    private int warrantyMonths;

    public Electronics(String id, String name, double price, int stock, int warrantyMonths) {
        super(id, name, price, stock);
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public String getCategory() {
        return "Electronics";
    }

    @Override
    public String getExtraInfo() {
        return warrantyMonths + " Months Warranty";
    }

    @Override
    public String getRawExtraValue() {
        return String.valueOf(warrantyMonths);
    }

    @Override
    public double getDiscountPercent() {
        return 10.0;
    }
}