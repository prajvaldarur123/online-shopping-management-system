import java.util.ArrayList;

public class Store {
    private ArrayList<Product> products;
    private ArrayList<Order> orders;
    private Admin admin;
    private int productCount;
    private int orderCount;

    public Store() {
        products = new ArrayList<Product>();
        orders = new ArrayList<Order>();
        admin = new Admin("Store Admin", "admin@shop.com", "admin", "1234");
        productCount = 100;
        orderCount = 1000;
        addSampleProducts();
    }

    private void addSampleProducts() {
        products.add(new Electronics(nextProductId(), "Bluetooth Earbuds", 1500, 15, 12));
        products.add(new Electronics(nextProductId(), "Smart Watch", 3000, 10, 24));
        products.add(new Clothing(nextProductId(), "Cotton T-Shirt", 600, 25, "L"));
        products.add(new Clothing(nextProductId(), "Denim Jacket", 1800, 12, "M"));
        products.add(new Grocery(nextProductId(), "Coffee Powder", 350, 30, "2027-05-10"));
        products.add(new Grocery(nextProductId(), "Green Tea Pack", 250, 40, "2027-08-20"));
    }

    public String nextProductId() {
        productCount++;
        return "P" + productCount;
    }

    public boolean checkAdminLogin(String username, String password) {
        return admin.login(username, password);
    }

    public void addProduct(Product p) {
        products.add(p);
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

    public void checkout(Customer customer, Payment payment) throws OutOfStockException {
        Cart cart = customer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() > item.getProduct().getStock()) {
                throw new OutOfStockException("Not enough stock for " + item.getProduct().getName());
            }
        }
        double total = cart.getTotalAmount();
        payment.pay(total);

        for (CartItem item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        orderCount++;
        Order order = new Order("ORD" + orderCount, customer, cart.getItems(), payment, total);
        orders.add(order);
        customer.addOrder(order);
        cart.clear();

        System.out.println("\nOrder placed successfully!");
        order.printReceipt();
    }

    public void showOrders(ArrayList<Order> orderList) {
        if (orderList.isEmpty()) {
            System.out.println("\nNo orders found.");
            return;
        }
        System.out.println("\n=================================================================");
        System.out.printf("%-10s %-18s %-18s %-12s%n", "Order ID", "Customer", "Payment", "Total");
        System.out.println("-----------------------------------------------------------------");
        for (Order o : orderList) {
            System.out.printf("%-10s %-18s %-18s Rs. %-8.2f%n",
                    o.getOrderId(),
                    o.getCustomer().getName(),
                    o.getPayment().getMode(),
                    o.getTotalAmount());
        }
        System.out.println("=================================================================");
    }

    public void showAllOrders() {
        showOrders(orders);
        double revenue = 0;
        for (Order o : orders) {
            revenue = revenue + o.getTotalAmount();
        }
        System.out.printf("Total Store Revenue: Rs. %.2f%n", revenue);
    }
}