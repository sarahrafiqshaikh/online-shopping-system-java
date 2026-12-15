# 🛒 Online Shopping System

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk)
![OOP](https://img.shields.io/badge/Paradigm-OOP-blue?style=for-the-badge)
![Platform](https://img.shields.io/badge/Platform-Cross--Platform-green?style=for-the-badge)

## Overview

An online shopping system developed in Java to demonstrate the practical
application of Object-Oriented Programming (OOP) principles in an
e-commerce environment.

The project models real-world shopping operations, including product
management, shopping cart functionality, inventory tracking, payment
processing, and order management.

The primary focus is on modularity, code reusability, maintainability,
and extensibility.

## Application Preview

<table>
  <tr>
    <td align="center" width="50%">
      <b>Product Catalog</b>
      <img src="screenshots/homepage.png" width="100%">
    </td>
    <td align="center" width="50%">
      <b>Shopping Cart</b>
      <img src="screenshots/cart.png" width="100%">
    </td>
  </tr>
  <tr>
    <td align="center">
      <b>Order Management</b>
      <img src="screenshots/orders.png" width="100%">
    </td>
    <td align="center">
      <b>Admin Dashboard</b>
      <img src="screenshots/admin.png" width="100%">
    </td>
  </tr>
</table>

## Features

### Customer
- Browse and search products
- Filter products by category and price
- Add, update, and remove shopping cart items
- Apply discount coupons
- Select a payment method
- Place and cancel orders
- View order history

### Administration
- Add, update, and remove products
- Manage inventory and stock availability
- Update order status
- Track delivered sales

## Object-Oriented Programming Concepts

| Concept | Implementation |
|---------|----------------|
| Encapsulation | Private attributes with controlled access and validation |
| Inheritance | Electronics, Clothing, and Book extend the Product class |
| Abstraction | Abstract Product class and Payment interface |
| Polymorphism | Category-specific discounts and payment processing |
| Method Overloading | Multiple methods for adding products to the cart |
| Method Overriding | Category-specific discount calculations |
| Composition | ShoppingCart contains Item objects |
| Exception Handling | Validation of stock, quantities, and order operations |

## System Architecture

![UML Class Diagram](docs/Classes.svg)

## Technologies Used

- Java 17+
- Java Collections Framework
- Java HTTP Server
- HTML5
- CSS3
- JavaScript

## Project Structure

```text
online-shopping-system-java/
├── src/
│   ├── Main.java
│   ├── Product.java
│   ├── Electronics.java
│   ├── Clothing.java
│   ├── Book.java
│   ├── Payment.java
│   ├── DemoCard.java
│   ├── CashOnDelivery.java
│   ├── ShoppingCart.java
│   ├── Order.java
│   ├── Store.java
│   ├── Views.java
│   └── style.css
├── tests/
│   └── ShopTest.java
├── docs/
│   ├── Classes.svg
│   └── Classes.dot
├── Run-Windows.bat
├── run.sh
└── README.md
```

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 17 or higher
- Web browser

### Clone the Repository

```bash
git clone https://github.com/sarahrafiqshaikh/online-shopping-system-java.git
cd online-shopping-system-java
```

### Run on Windows

```powershell
.\Run-Windows.bat
```

### Run on Linux or macOS

```bash
sh run.sh
```

The application starts a local HTTP server and opens the shopping
interface in the default web browser.

## Testing

Automated tests validate the following functionalities:

- Product discount calculations
- Shopping cart operations
- Inventory validation
- Coupon processing
- Order placement and cancellation
- Order status transitions
- Exception handling

## Future Enhancements

- Database integration using MySQL and JDBC
- User authentication and role-based authorization
- RESTful API development
- Persistent order history
- Personalized product recommendations

## Project Scope

This educational application uses in-memory storage and simulated
payment methods. Data resets when the application restarts.

## Author

**Sarah Rafiq Shaikh**

BS Computer Science | University of Karachi

[GitHub](https://github.com/sarahrafiqshaikh)
