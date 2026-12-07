import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;

public class WebServer {
    private static Store store = new Store();

    public static void main(String[] args) throws IOException {
        int port = 8085;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/products", new ProductsHandler());
        server.createContext("/api/checkout", new CheckoutHandler());
        server.createContext("/api/orders", new OrdersHandler());
        server.createContext("/api/admin/login", new AdminLoginHandler());
        server.createContext("/api/admin/add-product", new AddProductHandler());
        server.createContext("/api/admin/restock", new RestockHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("======================================================");
        System.out.println("  SmartCart Web App running at http://localhost:" + port);
        System.out.println("  Press Ctrl+C to stop the server.");
        System.out.println("======================================================");
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            File file = new File("web" + path);
            if (!file.exists() || file.isDirectory()) {
                sendText(exchange, 404, "text/plain", "File not found");
                return;
            }
            String contentType = "text/html";
            if (path.endsWith(".css")) {
                contentType = "text/css";
            } else if (path.endsWith(".js")) {
                contentType = "application/javascript";
            }
            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class ProductsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            ArrayList<Product> list = store.getProducts();
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < list.size(); i++) {
                Product p = list.get(i);
                if (i > 0) {
                    sb.append(",");
                }
                sb.append("{");
                sb.append("\"id\":\"").append(escape(p.getId())).append("\",");
                sb.append("\"name\":\"").append(escape(p.getName())).append("\",");
                sb.append("\"category\":\"").append(escape(p.getCategory())).append("\",");
                sb.append("\"price\":").append(String.format("%.2f", p.getPrice())).append(",");
                sb.append("\"finalPrice\":").append(String.format("%.2f", p.getFinalPrice())).append(",");
                sb.append("\"discountPercent\":").append(String.format("%.0f", p.getDiscountPercent())).append(",");
                sb.append("\"stock\":").append(p.getStock()).append(",");
                sb.append("\"extraInfo\":\"").append(escape(p.getExtraInfo())).append("\"");
                sb.append("}");
            }
            sb.append("]");
            sendJson(exchange, 200, sb.toString());
        }
    }

    static class CheckoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            HashMap<String, String> data = parseForm(readBody(exchange));
            String name = data.getOrDefault("name", "Guest");
            String email = data.getOrDefault("email", "guest@shop.com");
            String paymentType = data.getOrDefault("paymentType", "COD");
            String paymentDetail1 = data.getOrDefault("detail1", "");
            String paymentDetail2 = data.getOrDefault("detail2", "");
            String itemsStr = data.getOrDefault("items", "");

            if (itemsStr.trim().isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"Cart is empty\"}");
                return;
            }

            Customer customer = new Customer(name, email);
            try {
                String[] pairs = itemsStr.split(",");
                for (String pair : pairs) {
                    String[] parts = pair.split(":");
                    if (parts.length == 2) {
                        Product p = store.findProductById(parts[0]);
                        int qty = Integer.parseInt(parts[1]);
                        if (p == null) {
                            sendJson(exchange, 400, "{\"error\":\"Product not found: " + escape(parts[0]) + "\"}");
                            return;
                        }
                        customer.getCart().addItem(p, qty);
                    }
                }

                Payment payment;
                if (paymentType.equalsIgnoreCase("CARD")) {
                    payment = new CardPayment(paymentDetail1, paymentDetail2);
                } else if (paymentType.equalsIgnoreCase("UPI")) {
                    payment = new UpiPayment(paymentDetail1);
                } else {
                    payment = new CashOnDelivery(paymentDetail1);
                }

                Order order = store.checkout(customer, payment);
                if (order == null) {
                    sendJson(exchange, 400, "{\"error\":\"Cart is empty\"}");
                    return;
                }

                String json = "{"
                        + "\"success\":true,"
                        + "\"orderId\":\"" + escape(order.getOrderId()) + "\","
                        + "\"customerName\":\"" + escape(order.getCustomer().getName()) + "\","
                        + "\"customerEmail\":\"" + escape(order.getCustomer().getEmail()) + "\","
                        + "\"paymentMode\":\"" + escape(order.getPayment().getMode()) + "\","
                        + "\"totalAmount\":" + String.format("%.2f", order.getTotalAmount())
                        + "}";
                sendJson(exchange, 200, json);
            } catch (OutOfStockException e) {
                sendJson(exchange, 400, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid checkout request\"}");
            }
        }
    }

    static class OrdersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getRawQuery();
            String email = null;
            if (query != null && !query.isEmpty()) {
                HashMap<String, String> params = parseForm(query);
                email = params.get("email");
            }
            String ordersJson = store.getOrdersJson(email);
            double revenue = store.getTotalRevenue();
            String response = "{\"orders\":" + ordersJson + ",\"totalRevenue\":" + String.format("%.2f", revenue) + "}";
            sendJson(exchange, 200, response);
        }
    }

    static class AdminLoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            HashMap<String, String> data = parseForm(readBody(exchange));
            String username = data.getOrDefault("username", "");
            String password = data.getOrDefault("password", "");
            if (store.checkAdminLogin(username, password)) {
                sendJson(exchange, 200, "{\"success\":true}");
            } else {
                sendJson(exchange, 401, "{\"success\":false,\"error\":\"Invalid username or password\"}");
            }
        }
    }

    static class AddProductHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            HashMap<String, String> data = parseForm(readBody(exchange));
            try {
                String category = data.getOrDefault("category", "");
                String name = data.getOrDefault("name", "").trim();
                double price = Double.parseDouble(data.getOrDefault("price", "0"));
                int stock = Integer.parseInt(data.getOrDefault("stock", "0"));
                String extra = data.getOrDefault("extra", "").trim();

                if (name.isEmpty() || price <= 0 || stock < 0 || extra.isEmpty()) {
                    sendJson(exchange, 400, "{\"error\":\"Please fill all fields with valid values\"}");
                    return;
                }

                String id = store.nextProductId();
                Product product;
                if (category.equalsIgnoreCase("Electronics")) {
                    product = new Electronics(id, name, price, stock, Integer.parseInt(extra));
                } else if (category.equalsIgnoreCase("Clothing")) {
                    product = new Clothing(id, name, price, stock, extra);
                } else if (category.equalsIgnoreCase("Grocery")) {
                    product = new Grocery(id, name, price, stock, extra);
                } else {
                    sendJson(exchange, 400, "{\"error\":\"Invalid category\"}");
                    return;
                }

                store.addProduct(product);
                sendJson(exchange, 200, "{\"success\":true,\"id\":\"" + escape(id) + "\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid product details\"}");
            }
        }
    }

    static class RestockHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            HashMap<String, String> data = parseForm(readBody(exchange));
            try {
                String id = data.getOrDefault("id", "");
                int qty = Integer.parseInt(data.getOrDefault("qty", "0"));
                if (store.restockProduct(id, qty)) {
                    sendJson(exchange, 200, "{\"success\":true}");
                } else {
                    sendJson(exchange, 400, "{\"error\":\"Invalid product ID or quantity\"}");
                }
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"error\":\"Invalid restock request\"}");
            }
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private static HashMap<String, String> parseForm(String body) throws IOException {
        HashMap<String, String> map = new HashMap<String, String>();
        if (body == null || body.isEmpty()) {
            return map;
        }
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            if (idx > 0) {
                String key = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                String val = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                map.put(key, val);
            }
        }
        return map;
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json", json);
    }

    private static void sendText(HttpExchange exchange, int status, String contentType, String text) throws IOException {
        byte[] bytes = text.getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}