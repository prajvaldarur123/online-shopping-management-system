# SmartCart - Online Shopping Management System

A full-stack Online Shopping Management System built in **Java (OOP)** with a **Web Frontend (HTML/CSS/JS)**, **Java HTTP Backend**, and **SQLite JDBC Database**.

## Tech Stack (Architecture)

- **Frontend (Client UI):** HTML5, CSS3, and Vanilla JavaScript (`web/index.html`, `web/style.css`, `web/app.js`)
- **Backend (Business Logic & REST API):** Core Java OOP classes + Java's built-in `HttpServer` (`WebServer.java`), plus optional CLI (`Main.java`)
- **Database (Persistence):** SQLite (`shop.db`) connected via JDBC (`Database.java` + `sqlite-jdbc.jar`) with 3 tables (`products`, `orders`, `order_items`)

## OOP Concepts Demonstrated

- **Abstraction**: `Product` and `User` abstract classes; `Payment` interface
- **Encapsulation**: Private attributes with controlled getters and methods
- **Inheritance**: `Electronics`, `Clothing`, `Grocery` extend `Product`; `Customer`, `Admin` extend `User`
- **Polymorphism**: Method Overriding (`getCategory()`, `getExtraInfo()`, `getDiscountPercent()`, `getRole()`, `pay()`) & Method Overloading (`searchProduct(String)`, `searchProduct(double)`)
- **Composition**: `Customer` owns `Cart` & `ArrayList<Order>`; `Store` uses `Database`
- **Exception Handling**: Custom `OutOfStockException` and `SQLException`

## How to Run

### 1. Web Application (Frontend + Backend + Database)
```powershell
javac *.java
java -cp ".;sqlite-jdbc.jar" WebServer
```
Then open your browser at: **http://localhost:8085**

### 2. Console Application (Optional CLI Mode)
```powershell
java -cp ".;sqlite-jdbc.jar" Main
```

**Admin Login:** Username `admin` | Password `1234`