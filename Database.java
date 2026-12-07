import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Database {
    private static final String URL = "jdbc:sqlite:shop.db";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public void setupTables() {
        String createProducts = "CREATE TABLE IF NOT EXISTS products ("
                + "id TEXT PRIMARY KEY, "
                + "name TEXT, "
                + "category TEXT, "
                + "price REAL, "
                + "stock INTEGER, "
                + "extra_value TEXT)";

        String createOrders = "CREATE TABLE IF NOT EXISTS orders ("
                + "order_id TEXT PRIMARY KEY, "
                + "customer_name TEXT, "
                + "customer_email TEXT, "
                + "payment_mode TEXT, "
                + "total_amount REAL)";

        String createOrderItems = "CREATE TABLE IF NOT EXISTS order_items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "order_id TEXT, "
                + "product_id TEXT, "
                + "product_name TEXT, "
                + "quantity INTEGER, "
                + "amount REAL)";

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(createProducts);
            stmt.execute(createOrders);
            stmt.execute(createOrderItems);
        } catch (SQLException e) {
            System.out.println("Database setup error: " + e.getMessage());
        }
    }

    public ArrayList<Product> loadProducts() {
        ArrayList<Product> list = new ArrayList<Product>();
        String sql = "SELECT id, name, category, price, stock, extra_value FROM products";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock");
                String extra = rs.getString("extra_value");

                if (category.equalsIgnoreCase("Electronics")) {
                    list.add(new Electronics(id, name, price, stock, Integer.parseInt(extra)));
                } else if (category.equalsIgnoreCase("Clothing")) {
                    list.add(new Clothing(id, name, price, stock, extra));
                } else if (category.equalsIgnoreCase("Grocery")) {
                    list.add(new Grocery(id, name, price, stock, extra));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading products: " + e.getMessage());
        }
        return list;
    }

    public void insertProduct(Product p) {
        String sql = "INSERT INTO products(id, name, category, price, stock, extra_value) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getCategory());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getRawExtraValue());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error saving product: " + e.getMessage());
        }
    }

    public void updateStock(String productId, int newStock) {
        String sql = "UPDATE products SET stock = ? WHERE id = ?";

        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setString(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating stock: " + e.getMessage());
        }
    }

    public void saveOrder(Order order) {
        String orderSql = "INSERT INTO orders(order_id, customer_name, customer_email, payment_mode, total_amount) VALUES(?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items(order_id, product_id, product_name, quantity, amount) VALUES(?, ?, ?, ?, ?)";

        try (Connection conn = connect()) {
            try (PreparedStatement ps = conn.prepareStatement(orderSql)) {
                ps.setString(1, order.getOrderId());
                ps.setString(2, order.getCustomer().getName());
                ps.setString(3, order.getCustomer().getEmail());
                ps.setString(4, order.getPayment().getMode());
                ps.setDouble(5, order.getTotalAmount());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                for (CartItem item : order.getItems()) {
                    ps.setString(1, order.getOrderId());
                    ps.setString(2, item.getProduct().getId());
                    ps.setString(3, item.getProduct().getName());
                    ps.setInt(4, item.getQuantity());
                    ps.setDouble(5, item.getTotalPrice());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving order: " + e.getMessage());
        }
    }

    public int getNextOrderNumber() {
        int max = 1000;
        String sql = "SELECT order_id FROM orders";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String id = rs.getString("order_id");
                if (id.startsWith("ORD")) {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > max) {
                        max = num;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error reading order count: " + e.getMessage());
        }
        return max;
    }

    public int getNextProductNumber() {
        int max = 100;
        String sql = "SELECT id FROM products";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String id = rs.getString("id");
                if (id.startsWith("P")) {
                    int num = Integer.parseInt(id.substring(1));
                    if (num > max) {
                        max = num;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error reading product count: " + e.getMessage());
        }
        return max;
    }

    public void showCustomerOrders(String email) {
        String sql = "SELECT order_id, customer_name, payment_mode, total_amount FROM orders WHERE LOWER(customer_email) = LOWER(?)";
        boolean found = false;

        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n=================================================================");
            System.out.printf("%-10s %-18s %-18s %-12s%n", "Order ID", "Customer", "Payment", "Total");
            System.out.println("-----------------------------------------------------------------");
            while (rs.next()) {
                found = true;
                System.out.printf("%-10s %-18s %-18s Rs. %-8.2f%n",
                        rs.getString("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("payment_mode"),
                        rs.getDouble("total_amount"));
            }
            if (!found) {
                System.out.println("No orders found for " + email);
            }
            System.out.println("=================================================================");
        } catch (SQLException e) {
            System.out.println("Error reading orders: " + e.getMessage());
        }
    }

    public void showAllOrders() {
        String sql = "SELECT order_id, customer_name, payment_mode, total_amount FROM orders";
        boolean found = false;
        double revenue = 0;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n=================================================================");
            System.out.printf("%-10s %-18s %-18s %-12s%n", "Order ID", "Customer", "Payment", "Total");
            System.out.println("-----------------------------------------------------------------");
            while (rs.next()) {
                found = true;
                double total = rs.getDouble("total_amount");
                revenue = revenue + total;
                System.out.printf("%-10s %-18s %-18s Rs. %-8.2f%n",
                        rs.getString("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("payment_mode"),
                        total);
            }
            if (!found) {
                System.out.println("No orders placed yet.");
            }
            System.out.println("=================================================================");
            System.out.printf("Total Store Revenue: Rs. %.2f%n", revenue);
        } catch (SQLException e) {
            System.out.println("Error reading orders: " + e.getMessage());
        }
    }

    public String getOrdersJson(String email) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean hasEmail = (email != null && !email.trim().isEmpty());
        String sql = hasEmail
                ? "SELECT order_id, customer_name, customer_email, payment_mode, total_amount FROM orders WHERE LOWER(customer_email) = LOWER(?) ORDER BY order_id DESC"
                : "SELECT order_id, customer_name, customer_email, payment_mode, total_amount FROM orders ORDER BY order_id DESC";

        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasEmail) {
                ps.setString(1, email.trim());
            }
            ResultSet rs = ps.executeQuery();
            boolean first = true;
            while (rs.next()) {
                if (!first) {
                    sb.append(",");
                }
                first = false;
                sb.append("{");
                sb.append("\"orderId\":\"").append(escapeJson(rs.getString("order_id"))).append("\",");
                sb.append("\"customerName\":\"").append(escapeJson(rs.getString("customer_name"))).append("\",");
                sb.append("\"customerEmail\":\"").append(escapeJson(rs.getString("customer_email"))).append("\",");
                sb.append("\"paymentMode\":\"").append(escapeJson(rs.getString("payment_mode"))).append("\",");
                sb.append("\"totalAmount\":").append(String.format("%.2f", rs.getDouble("total_amount")));
                sb.append("}");
            }
        } catch (SQLException e) {
            System.out.println("Error reading orders JSON: " + e.getMessage());
        }
        sb.append("]");
        return sb.toString();
    }

    public double getTotalRevenue() {
        String sql = "SELECT SUM(total_amount) AS total FROM orders";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.out.println("Error reading revenue: " + e.getMessage());
        }
        return 0.0;
    }

    private String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}