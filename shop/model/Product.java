package shop.model;

import java.util.Objects;

public final class Product {
    private final String id;
    private ProductDetails details;
    private int stock;
    private boolean active = true;
    private final long createdOrder;

    public Product(String id, ProductDetails details, int stock, long createdOrder) {
        this.id = Checks.text(id, "Product id");
        this.details = Objects.requireNonNull(details);
        if (stock < 0) {
            throw new IllegalArgumentException("Negative stock");
        }
        this.stock = stock;
        this.createdOrder = createdOrder;
    }

    public String getId() {
        return id;
    }
    public ProductDetails getDetails() {
        return details;
    }
    public int getStock() {
        return stock;
    }
    public boolean isActive() {
        return active;
    }
    public long getCreatedOrder() {
        return createdOrder;
    }

    public void edit(ProductDetails details) {
        this.details = Objects.requireNonNull(details);
    }

    public void deactivate() {
        active = false;
    }

    public void changeStock(int difference) {
        int next = Math.addExact(stock, difference);
        if (next < 0) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        stock = next;
    }

    public void requireAvailable(int quantity) {
        Checks.positive(quantity);
        if (!active || quantity > stock) {
            throw new IllegalArgumentException("Product unavailable or insufficient stock");
        }
    }
}
