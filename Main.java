import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static Store store = new Store();

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("        ONLINE SHOPPING MANAGEMENT SYSTEM         ");
        System.out.println("==================================================");

        int choice = 0;
        while (choice != 3) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Customer Portal");
            System.out.println("2. Admin Portal");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                customerMenu();
            } else if (choice == 2) {
                adminMenu();
            } else if (choice == 3) {
                System.out.println("Thank you for shopping with us!");
            } else {
                System.out.println("Invalid choice.");
            }
        }
        sc.close();
    }

    static void customerMenu() {
        System.out.print("\nEnter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter your email: ");
        String email = sc.nextLine();

        Customer customer = new Customer(name, email);
        System.out.println("Welcome " + customer.getName() + " [" + customer.getRole() + "]");

        int choice = 0;
        while (choice != 7) {
            System.out.println("\n--- CUSTOMER MENU ---");
            System.out.println("1. View All Products");
            System.out.println("2. Search Products");
            System.out.println("3. Add Product to Cart");
            System.out.println("4. View / Remove from Cart");
            System.out.println("5. Checkout & Pay");
            System.out.println("6. View My Orders");
            System.out.println("7. Back to Main Menu");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    store.showProducts();
                    break;
                case 2:
                    searchMenu();
                    break;
                case 3:
                    addToCart(customer);
                    break;
                case 4:
                    manageCart(customer);
                    break;
                case 5:
                    checkoutMenu(customer);
                    break;
                case 6:
                    store.showOrders(customer.getOrders());
                    break;
                case 7:
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    static void searchMenu() {
        System.out.println("\n1. Search by Name or Category");
        System.out.println("2. Search by Maximum Price");
        System.out.print("Enter choice: ");
        int opt = sc.nextInt();
        sc.nextLine();

        if (opt == 1) {
            System.out.print("Enter keyword: ");
            String keyword = sc.nextLine();
            store.searchProduct(keyword);
        } else if (opt == 2) {
            System.out.print("Enter maximum price: Rs. ");
            double maxPrice = sc.nextDouble();
            sc.nextLine();
            store.searchProduct(maxPrice);
        } else {
            System.out.println("Invalid option.");
        }
    }

    static void addToCart(Customer customer) {
        store.showProducts();
        System.out.print("Enter Product ID: ");
        String id = sc.nextLine();
        Product p = store.findProductById(id);

        if (p == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();
        sc.nextLine();

        try {
            customer.getCart().addItem(p, qty);
            System.out.println("Added to cart.");
        } catch (OutOfStockException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void manageCart(Customer customer) {
        Cart cart = customer.getCart();
        cart.showCart();
        if (cart.isEmpty()) {
            return;
        }
        System.out.println("1. Remove an item   2. Clear cart   3. Back");
        System.out.print("Enter choice: ");
        int opt = sc.nextInt();
        sc.nextLine();

        if (opt == 1) {
            System.out.print("Enter Product ID to remove: ");
            String id = sc.nextLine();
            if (cart.removeItem(id)) {
                System.out.println("Item removed.");
            } else {
                System.out.println("Item not found in cart.");
            }
        } else if (opt == 2) {
            cart.clear();
            System.out.println("Cart cleared.");
        }
    }

    static void checkoutMenu(Customer customer) {
        Cart cart = customer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        cart.showCart();
        System.out.println("Select Payment Method:");
        System.out.println("1. Card Payment");
        System.out.println("2. UPI Payment");
        System.out.println("3. Cash on Delivery");
        System.out.print("Enter choice: ");
        int opt = sc.nextInt();
        sc.nextLine();

        Payment payment = null;
        if (opt == 1) {
            System.out.print("Enter Card Holder Name: ");
            String holder = sc.nextLine();
            System.out.print("Enter Card Number: ");
            String number = sc.nextLine();
            payment = new CardPayment(holder, number);
        } else if (opt == 2) {
            System.out.print("Enter UPI ID: ");
            String upi = sc.nextLine();
            payment = new UpiPayment(upi);
        } else if (opt == 3) {
            System.out.print("Enter Delivery Address: ");
            String address = sc.nextLine();
            payment = new CashOnDelivery(address);
        } else {
            System.out.println("Invalid payment option.");
            return;
        }

        try {
            store.checkout(customer, payment);
        } catch (OutOfStockException e) {
            System.out.println("Checkout failed: " + e.getMessage());
        }
    }

    static void adminMenu() {
        System.out.print("\nEnter Admin Username: ");
        String user = sc.nextLine();
        System.out.print("Enter Admin Password: ");
        String pass = sc.nextLine();

        if (!store.checkAdminLogin(user, pass)) {
            System.out.println("Wrong username or password.");
            return;
        }

        System.out.println("Admin Login Successful!");
        int choice = 0;
        while (choice != 5) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. View Inventory");
            System.out.println("2. Add New Product");
            System.out.println("3. Restock Product");
            System.out.println("4. View All Orders & Revenue");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    store.showProducts();
                    break;
                case 2:
                    addNewProduct();
                    break;
                case 3:
                    restockProduct();
                    break;
                case 4:
                    store.showAllOrders();
                    break;
                case 5:
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    static void addNewProduct() {
        System.out.println("\nSelect Category: 1. Electronics  2. Clothing  3. Grocery");
        System.out.print("Enter choice: ");
        int cat = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Price: Rs. ");
        double price = sc.nextDouble();
        System.out.print("Enter Stock: ");
        int stock = sc.nextInt();
        sc.nextLine();

        String id = store.nextProductId();

        if (cat == 1) {
            System.out.print("Enter Warranty (months): ");
            int months = sc.nextInt();
            sc.nextLine();
            store.addProduct(new Electronics(id, name, price, stock, months));
        } else if (cat == 2) {
            System.out.print("Enter Size (S/M/L/XL): ");
            String size = sc.nextLine();
            store.addProduct(new Clothing(id, name, price, stock, size));
        } else if (cat == 3) {
            System.out.print("Enter Expiry Date: ");
            String expiry = sc.nextLine();
            store.addProduct(new Grocery(id, name, price, stock, expiry));
        } else {
            System.out.println("Invalid category.");
            return;
        }
        System.out.println("Product added with ID: " + id);
    }

    static void restockProduct() {
        store.showProducts();
        System.out.print("Enter Product ID to restock: ");
        String id = sc.nextLine();
        Product p = store.findProductById(id);

        if (p == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.print("Enter quantity to add: ");
        int qty = sc.nextInt();
        sc.nextLine();

        p.addStock(qty);
        System.out.println("Stock updated successfully.");
    }
}