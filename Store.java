import java.util.ArrayList;
import java.util.List;

public class Store {
    private final ArrayList<Product> catalog = new ArrayList<>();
    private final ArrayList<Order> orders = new ArrayList<>();
    private int nextOrderNumber = 1001;

    public Store() {
        catalog.add(new RegularProduct("P1", "Wireless Mouse", 350.00));
        catalog.add(new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10));
        catalog.add(new FragileProduct("P3", "Glass Vase", 480.00, 30.00));
        catalog.add(new BulkProduct("P4", "Notebook A5", 45.00, 10, 15));
        catalog.add(new RegularProduct("P5", "Desk Lamp", 900.00));
        catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00));
    }

    public List<Product> getCatalog() {
        return List.copyOf(catalog);
    }

    public Product findProduct(String productId) {
        String id = productId.trim();
        for (int i = 0; i < catalog.size(); i++) {
            if (catalog.get(i).getId().equalsIgnoreCase(id)) {
                return catalog.get(i);
            }
        }
        throw new IllegalArgumentException("Product not found: " + id);
    }

    public Order createOrder(String customerName) {
        Order order = new Order("ORD-" + nextOrderNumber, customerName);
        orders.add(order);
        nextOrderNumber++;
        return order;
    }

    public Order findOrder(String orderId) {
        String id = orderId.trim();
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equalsIgnoreCase(id)) {
                return orders.get(i);
            }
        }
        throw new IllegalArgumentException("Order not found: " + id);
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }
}
