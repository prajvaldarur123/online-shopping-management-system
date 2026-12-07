public abstract class Product {
    private String id;
    private String name;
    private double price;
    private int stock;

    public Product(String id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public abstract String getCategory();

    public abstract String getExtraInfo();

    public abstract String getRawExtraValue();

    public abstract double getDiscountPercent();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public double getFinalPrice() {
        double discount = price * getDiscountPercent() / 100.0;
        return price - discount;
    }

    public void reduceStock(int qty) throws OutOfStockException {
        if (qty > stock) {
            throw new OutOfStockException("Not enough stock for " + name + ". Available: " + stock);
        }
        stock = stock - qty;
    }

    public void addStock(int qty) {
        if (qty > 0) {
            stock = stock + qty;
        }
    }
}