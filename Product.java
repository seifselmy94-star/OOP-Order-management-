public abstract class Product {
    private final String id;
    private final String name;
    private final double basePrice;


    public Product(String id, String name, double basePrice) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id must be not empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must be not empty");
        }
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Base Price must be greater than 0");
        }
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
    }

    public abstract double calculateItemTotal(int quantity);

    public abstract String getPricingNote();

    protected void validateQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1.");
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }
}
