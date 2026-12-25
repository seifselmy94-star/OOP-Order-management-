import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Store store = new Store();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                System.out.print("Choose an option: ");
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1:
                        viewProducts();
                        break;
                    case 2:
                        createOrder();
                        break;
                    case 3:
                        addProduct();
                        break;
                    case 4:
                        removeProduct();
                        break;
                    case 5:
                        viewOrderDetails();
                        break;
                    case 6:
                        payForOrder();
                        break;
                    case 7:
                        shipOrder();
                        break;
                    case 8:
                        deliverOrder();
                        break;
                    case 9:
                        cancelOrder();
                        break;
                    case 10:
                        viewAllOrders();
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    private static String readText(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private static int readInt(String message) {
        return Integer.parseInt(readText(message).trim());
    }

    private static double readDouble(String message) {
        double value = Double.parseDouble(readText(message).trim());
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new NumberFormatException("Not a valid number");
        }
        return value;
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }

    private static void viewProducts() {
        System.out.println("--- Product Catalog ---");
        System.out.printf("%-5s %-18s %-10s %s%n", "ID", "Name", "Price", "Pricing");
        List<Product> catalog = store.getCatalog();
        for (int i = 0; i < catalog.size(); i++) {
            Product product = catalog.get(i);
            System.out.printf("%-5s %-18s %-10s %s%n", product.getId(), product.getName(),
                    money(product.getBasePrice()), product.getPricingNote());
        }
    }

    private static void createOrder() {
        String customerName = readText("Customer name: ");
        Order order = store.createOrder(customerName);
        System.out.println("Order " + order.getOrderId() + " created for " + order.getCustomerName()
                + ". Status: " + order.getStatus());
    }

    private static void addProduct() {
        Order order = store.findOrder(readText("Order ID: "));
        Product product = store.findProduct(readText("Product ID: "));
        int quantity = readInt("Quantity: ");
        OrderItem orderItem = order.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + product.getName() + " to " + order.getOrderId()
                + ". Now: quantity " + orderItem.getQuantity() + ", line total " + money(orderItem.getTotal()));
    }

    private static void removeProduct() {
        Order order = store.findOrder(readText("Order ID: "));
        String productId = readText("Product ID: ").trim();
        order.removeItem(productId);
        System.out.println("Removed " + productId.toUpperCase() + " from " + order.getOrderId()
                + ". New total: " + money(order.calculateTotal()));
    }

    private static void viewOrderDetails() {
        Order order = store.findOrder(readText("Order ID: "));
        String line = "----------------------------------------------";
        System.out.println(line);
        System.out.println("Order: " + order.getOrderId() + "   Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.println(line);
        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            System.out.printf("%-3s %-18s %-5s %s%n", "#", "Product", "Qty", "Line Total");
            for (int i = 0; i < items.size(); i++) {
                OrderItem orderItem = items.get(i);
                System.out.printf("%-3d %-18s %-5d %s%n", i + 1, orderItem.getProduct().getName(),
                        orderItem.getQuantity(), money(orderItem.getTotal()));
            }
        }
        System.out.println(line);
        System.out.println("Order Total: " + money(order.calculateTotal()));
        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + money(order.getPaymentFee()) + " | Amount charged: " + money(order.getAmountPaid()));
        }
    }

    private static void payForOrder() {
        Order order = store.findOrder(readText("Order ID: "));
        System.out.println("Order total: " + money(order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        int methodChoice = readInt("Choose method: ");
        PaymentMethod method;
        switch (methodChoice) {
            case 1:
                method = new CashOnDelivery();
                break;
            case 2:
                String holderName = readText("Card holder name: ");
                String cardNumber = readText("Card number: ").trim();
                double limit = readDouble("Available limit: ");
                method = new CardPayment(holderName, cardNumber, limit);
                break;
            case 3:
                String phone = readText("Phone number: ").trim();
                double balance = readDouble("Balance: ");
                method = new WalletPayment(phone, balance);
                break;
            default:
                throw new IllegalArgumentException("Invalid payment method. Please choose 1, 2 or 3.");
        }
        boolean paid = order.pay(method);
        if (paid) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.println("Order total: " + money(order.calculateTotal()) + " | Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName() + ". Order " + order.getOrderId()
                    + " is still " + order.getStatus() + ".");
        }
    }

    private static void shipOrder() {
        Order order = store.findOrder(readText("Order ID: "));
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void deliverOrder() {
        Order order = store.findOrder(readText("Order ID: "));
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void cancelOrder() {
        Order order = store.findOrder(readText("Order ID: "));
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        if (refund > 0) {
            System.out.println("Refund: " + money(refund) + " (the payment fee of "
                    + money(order.getPaymentFee()) + " is not refunded)");
        } else {
            System.out.println("No refund is needed.");
        }
    }

    private static void viewAllOrders() {
        List<Order> orders = store.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("--- All Orders ---");
        System.out.printf("%-10s %-15s %-6s %-10s %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            System.out.printf("%-10s %-15s %-6d %-10s %s%n", order.getOrderId(), order.getCustomerName(),
                    order.getItems().size(), money(order.calculateTotal()), order.getStatus());
        }
    }
}
