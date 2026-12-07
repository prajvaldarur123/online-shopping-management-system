# Online Shopping Management System

A simple, console-based Online Shopping Management System built in Java demonstrating core Object-Oriented Programming (OOP) concepts with **SQLite JDBC Database** persistence.

## OOP & Database Concepts Used

- **Abstraction**: `Product` and `User` abstract classes; `Payment` interface
- **Encapsulation**: Private attributes with controlled getters and methods across all classes
- **Inheritance**: `Electronics`, `Clothing`, and `Grocery` extend `Product`; `Customer` and `Admin` extend `User`
- **Polymorphism**:
  - Method Overriding (`getCategory()`, `getExtraInfo()`, `getRawExtraValue()`, `getDiscountPercent()`, `getRole()`, `pay()`)
  - Method Overloading (`searchProduct(String keyword)` and `searchProduct(double maxPrice)`)
- **Composition**: `Customer` owns a `Cart` and order history (`ArrayList<Order>`); `Store` uses `Database`
- **Exception Handling**: Custom `OutOfStockException` for inventory validation and `SQLException` for JDBC
- **Database (JDBC + SQLite)**: Persistent `shop.db` with 3 relational tables (`products`, `orders`, `order_items`) using `Connection`, `Statement`, `PreparedStatement`, and `ResultSet`

## Features

- **Customer Portal**: Browse products, search by keyword/category or maximum price, add/remove items in cart, checkout with Card / UPI / Cash on Delivery, print receipts, and view saved order history by email.
- **Admin Portal**: Login (`admin` / `1234`), view inventory, add new products, restock products, and view all saved orders & total store revenue.
- **Persistent Storage**: All products, stock updates, and orders are automatically saved to `shop.db` and reloaded on restart.

## How to Run

**Windows (PowerShell / CMD):**
```powershell
javac *.java
java -cp ".;sqlite-jdbc.jar" Main
```

**Linux / macOS:**
```bash
javac *.java
java -cp ".:sqlite-jdbc.jar" Main
```