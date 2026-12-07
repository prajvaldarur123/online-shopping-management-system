import java.util.ArrayList;

public class Store {
    private ArrayList<Product> products;
    private Database db;
    private Admin admin;
    private int productCount;
    private int orderCount;

    public Store() {
        db = new Database();
        db.setupTables();
        admin = new Admin("Store Admin", "admin@shop.com", "admin", "1234");
        products = db.loadProducts();
        productCount = db.getNextProductNumber();
        orderCount = db.getNextOrderNumber();

        if (products.isEmpty()) {
            addSampleProducts();
        }
    }

    private void addSampleProducts() {
        addProduct(new Electronics(nextProductId(), "Bluetooth Earbuds", 1500, 15, 12));
        addProduct(new Electronics(nextProductId(), "Smart Watch", 3000, 10, 24));
        addProduct(new Clothing(nextProductId(), "Cotton T-Shirt", 600, 25, "L"));
        addProduct(new Clothing(nextProductId(), "Denim Jacket", 1800, 12, "M"));
        addProduct(new Grocery(nextProductId(), "Coffee Powder", 350, 30, "2027-05-10"));
        addProduct(new Grocery(nextProductId(), "Green Tea Pack", 250, 40, "2027-08-20"));
    }

    public String nextProductId() {
        productCount++;
        return "P" + productCount;
    }

    public boolean checkAdminLogin(String username, String password) {
        return admin.login(username, password);
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public void addProduct(Product p) {
        products.add(p);
        db.insertProduct(p);
    }

    public boolean restockProduct(String id, int qty) {
        Product p = findProductById(id);
        if (p == null || qty <= 0) {
            return false;
        }
        p.addStock(qty);
        db.updateStock(p.getId(), p.getStock());
        return true;
    }

    public Product findProductById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    public void showProducts() {
        showProductList(products);
    }

    public void searchProduct(String keyword) {
        ArrayList<Product> result = new ArrayList<Product>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase())
                    || p.getCategory().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        showProductList(result);
    }

    public void searchProduct(double maxPrice) {
        ArrayList<Product> result = new ArrayList<Product>();
        for (Product p : products) {
            if (p.getFinalPrice() <= maxPrice) {
                result.add(p);
            }
        }
        showProductList(result);
    }

    private void showProductList(ArrayList<Product> list) {
        if (list.isEmpty()) {
            System.out.println("\nNo products found.");
            return;
        }
        System.out.println("\n=======================================================================================");
        System.out.printf("%-6s %-20s %-12s %-11s %-11s %-6s %-18s%n",
                "ID", "Name", "Category", "Price", "Offer", "Stock", "Details");
        System.out.println("---------------------------------------------------------------------------------------");
        for (Product p : list) {
            System.out.printf("%-6s %-20s %-12s Rs.%-8.2f Rs.%-8.2f %-6d %-18s%n",
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getPrice(),
                    p.getFinalPrice(),
                    p.getStock(),
                    p.getExtraInfo());
        }
        System.out.println("=======================================================================================");
    }

    public Order checkout(Customer customer, Payment payment) throws OutOfStockException {
        Cart cart = customer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return null;
        }
        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() > item.getProduct().getStock()) {
                throw new OutOfStockException("Not enough stock for " + item.getProduct().getName());
            }
        }
        double total = cart.getTotalAmount();
        payment.pay(total);

        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            p.reduceStock(item.getQuantity());
            db.updateStock(p.getId(), p.getStock());
        }

        orderCount++;
        Order order = new Order("ORD" + orderCount, customer, cart.getItems(), payment, total);
        db.saveOrder(order);
        customer.addOrder(order);
        cart.clear();

        System.out.println("\nOrder placed successfully!");
        order.printReceipt();
        return order;
    }

    public void showCustomerOrders(String email) {
        db.showCustomerOrders(email);
    }

    public void showAllOrders() {
        db.showAllOrders();
    }

    public String getOrdersJson(String email) {
        return db.getOrdersJson(email);
    }

    public double getTotalRevenue() {
        return db.getTotalRevenue();
    }
}