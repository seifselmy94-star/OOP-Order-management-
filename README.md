# ShopEase Order Management System

A console application (Java, OOP) that replaces the paper notebook of the ShopEase store.
The staff can view products, create orders, add/remove products, pay with a simulated payment method,
and move the order from PENDING to PAID, SHIPPED and DELIVERED (or cancel it when that is allowed).

## Java version

Java 21 (Eclipse Adoptium JDK 21). Only the standard JDK is used, no libraries.

## How to compile and run

Open a terminal in the project folder (the folder that contains the .java files) and run:

```
javac -d out *.java
java -cp out Main
```

 You can also open the project in IntelliJ IDEA and run `Main`.

## Classes

| Class / Interface | Role |
|---|---|
| `OrderStatus` (enum) | The 5 statuses, their labels, and `canMoveTo` which decides the allowed status changes |
| `Product` (abstract) | Parent of all products: id, name, base price, validation |
| `RegularProduct` | base price x quantity |
| `BulkProduct` | discount on the whole amount when the quantity reaches the threshold |
| `FragileProduct` | (base price + packaging fee) x quantity |
| `OrderItem` | One line in an order: a `Product` and a quantity (1 to 50) |
| `PaymentMethod` (interface) | `getName`, `calculateFee`, `pay` |
| `CashOnDelivery`, `CardPayment`, `WalletPayment` | The three payment methods |
| `Order` | Items, total, payment and status rules |
| `Store` | The catalog, the orders, and the order IDs (ORD-1001, ORD-1002, ...) |
| `Main` | The console menu (only input and output, no business rules) |

## OOP concepts used

- **Encapsulation:** all fields are private, validation in constructors, `getItems()` returns a read-only copy.
- **Inheritance and abstraction:** three product types extend the abstract `Product`.
- **Interface:** `PaymentMethod` with three implementations.
- **Runtime polymorphism:** `OrderItem.getTotal()` and `Order.calculateTotal()` work with `Product` references,
  and `Order.pay()` works with a `PaymentMethod` reference. There is no `instanceof` or `getClass()` anywhere.
- **Enum with data and logic:** `OrderStatus` keeps the status rules in one place.

## Errors

The classes never print. They throw `IllegalArgumentException` (invalid value) or `IllegalStateException`
(action not allowed in the current status), and `Main` catches them and prints `Error: <message>`.
Typing letters or empty input never crashes the program.

## Sample run

See `sample-run.txt`. It covers one order for each payment method (Card, Cash on Delivery, Wallet),
declined payments, a cancellation with a refund, and many different error messages.

## Known problems

Nothing that does not work. Data is kept in memory only, so it is lost when the program closes (as required).
