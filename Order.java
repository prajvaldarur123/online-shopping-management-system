import java.util.ArrayList;

public class Order {
    private String orderId;
    private Customer customer;
    private ArrayList<CartItem> items;
    private Payment payment;
    private double totalAmount;

    public Order(String orderId, Customer customer, ArrayList<CartItem> items, Payment payment, double totalAmount) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<CartItem>(items);
        this.payment = payment;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public Payment getPayment() {
        return payment;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void printReceipt() {
        System.out.println("\n===================================================");
        System.out.println("                   ORDER RECEIPT                   ");
        System.out.println("===================================================");
        System.out.println("Order ID : " + orderId);
        System.out.println("Customer : " + customer.getName() + " (" + customer.getEmail() + ")");
        System.out.println("Payment  : " + payment.getMode());
        System.out.println("---------------------------------------------------");
        System.out.printf("%-6s %-20s %-5s %-12s%n", "ID", "Product", "Qty", "Amount");
        System.out.println("---------------------------------------------------");
        for (CartItem item : items) {
            System.out.printf("%-6s %-20s %-5d Rs. %-8.2f%n",
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getTotalPrice());
        }
        System.out.println("---------------------------------------------------");
        System.out.printf("GRAND TOTAL: Rs. %.2f%n", totalAmount);
        System.out.println("===================================================\n");
    }
}