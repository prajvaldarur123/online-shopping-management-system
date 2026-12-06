import java.util.ArrayList;

public class Customer extends User {
    private Cart cart;
    private ArrayList<Order> orders;

    public Customer(String name, String email) {
        super(name, email);
        this.cart = new Cart();
        this.orders = new ArrayList<Order>();
    }

    public Cart getCart() {
        return cart;
    }

    public ArrayList<Order> getOrders() {
        return orders;
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}