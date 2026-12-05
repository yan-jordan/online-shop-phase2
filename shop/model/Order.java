package shop.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class Order {
    private final String id;
    private final String userId;
    private final List<OrderItem> items;
    private final Address address;
    private final Money total;
    private OrderStatus status = OrderStatus.PENDING;

    public Order(String id, String userId, List<OrderItem> items, Address address) {
        this.id = Checks.text(id, "Order id");
        this.userId = Checks.text(userId, "User id");
        this.items = List.copyOf(items);
        this.address = Objects.requireNonNull(address);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Empty order");
        }
        Money sum = new Money(BigDecimal.ZERO);
        for (OrderItem item : this.items) {
            sum = sum.add(item.total());
        }
        total = sum;
    }

    public String getId() {
        return id;
    }
    public String getUserId() {
        return userId;
    }
    public List<OrderItem> getItems() {
        return items;
    }
    public Address getAddress() {
        return address;
    }
    public Money getTotal() {
        return total;
    }
    public OrderStatus getStatus() {
        return status;
    }

    public void markPaid() {
        if (status == OrderStatus.PAID) {
            throw new IllegalStateException("Order already paid");
        }
        status = OrderStatus.PAID;
    }
}
