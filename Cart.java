import java.util.ArrayList;

public class Cart {
    private ArrayList<CartItem> items;

    public Cart() {
        items = new ArrayList<CartItem>();
    }

    public void addItem(Product product, int qty) throws OutOfStockException {
        if (qty <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return;
        }
        for (CartItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(product.getId())) {
                int totalQty = item.getQuantity() + qty;
                if (totalQty > product.getStock()) {
                    throw new OutOfStockException("Only " + product.getStock() + " left in stock.");
                }
                item.setQuantity(totalQty);
                return;
            }
        }
        if (qty > product.getStock()) {
            throw new OutOfStockException("Only " + product.getStock() + " left in stock.");
        }
        items.add(new CartItem(product, qty));
    }

    public boolean removeItem(String productId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId().equalsIgnoreCase(productId)) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }

    public double getTotalAmount() {
        double total = 0;
        for (CartItem item : items) {
            total = total + item.getTotalPrice();
        }
        return total;
    }

    public void showCart() {
        if (items.isEmpty()) {
            System.out.println("\nYour cart is empty.");
            return;
        }
        System.out.println("\n==================== YOUR CART ====================");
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
        System.out.printf("Total Payable: Rs. %.2f%n", getTotalAmount());
        System.out.println("===================================================");
    }
}