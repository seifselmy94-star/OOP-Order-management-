import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String orderId;
    private final String customerName;
    private final ArrayList<OrderItem> items = new ArrayList<>();
    private OrderStatus status;
    private String paymentMethodName;
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId;
        this.customerName = customerName.trim();
        this.status = OrderStatus.PENDING;
        this.paymentMethodName = "";
        this.paymentFee = 0;
        this.amountPaid = 0;
    }

    public OrderItem addItem(Product product, int quantity) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Items can only be changed while the order is PENDING. Current status: " + status);
        }
        if (product == null) {
            throw new IllegalArgumentException("Product must be not null");
        }
        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem orderItem = items.get(i);
            if (orderItem.getProduct().getId().equalsIgnoreCase(product.getId())) {
                orderItem.increaseQuantity(quantity);
                return orderItem;
            }
        }
        OrderItem newItem = new OrderItem(product, quantity);
        items.add(newItem);
        return newItem;
    }

    public void removeItem(String productId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Items can only be changed while the order is PENDING. Current status: " + status);
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId().equalsIgnoreCase(productId.trim())) {
                items.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException("Product " + productId.trim() + " is not in order " + orderId + ".");
    }

    public double calculateTotal() {
        double total = 0;
        for (int i = 0; i < items.size(); i++) {
            total += items.get(i).getTotal();
        }
        return total;
    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method must be not null");
        }
        checkMove(OrderStatus.PAID);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }
        double total = calculateTotal();
        double fee = method.calculateFee(total);
        if (method.pay(total + fee)) {
            paymentMethodName = method.getName();
            paymentFee = fee;
            amountPaid = total + fee;
            status = OrderStatus.PAID;
            return true;
        }
        return false;
    }

    public void ship() {
        checkMove(OrderStatus.SHIPPED);
        status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        checkMove(OrderStatus.DELIVERED);
        status = OrderStatus.DELIVERED;
    }

    public double cancel() {
        checkMove(OrderStatus.CANCELLED);
        double refund = 0.00;
        if (status == OrderStatus.PAID) {
            refund = calculateTotal();
        }
        status = OrderStatus.CANCELLED;
        return refund;
    }

    private void checkMove(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move order " + orderId + " from " + status + " to " + next + ".");
        }
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }
}
