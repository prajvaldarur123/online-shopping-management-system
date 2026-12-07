public class Clothing extends Product {
    private String size;

    public Clothing(String id, String name, double price, int stock, String size) {
        super(id, name, price, stock);
        this.size = size;
    }

    @Override
    public String getCategory() {
        return "Clothing";
    }

    @Override
    public String getExtraInfo() {
        return "Size: " + size;
    }

    @Override
    public String getRawExtraValue() {
        return size;
    }

    @Override
    public double getDiscountPercent() {
        return 15.0;
    }
}