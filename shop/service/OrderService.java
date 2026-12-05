package shop.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import shop.model.Address;
import shop.model.Order;
import shop.model.OrderItem;
import shop.model.OrderStatus;
import shop.model.Payment;
import shop.model.PaymentStatus;

public final class OrderService implements PurchaseHistory, SalesMetrics {
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final UserService users;
    private final CheckoutItems carts;
    private final PaymentProcessor processor;

    public OrderService(UserService users, CheckoutItems carts, PaymentGateway gateway) {
        this.users = users;
        this.carts = carts;
        this.processor = new PaymentProcessor(gateway);
    }

    public Order placeOrder(String addressId) {
        Address address = users.currentUser().getAddress(addressId);
        Order order = new Order(UUID.randomUUID().toString(), users.currentUser().getId(),
                carts.checkoutItems(), address);
        orders.put(order.getId(), order);
        return order;
    }

    public Order getOwnOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null || !order.getUserId().equals(users.currentUser().getId())) {
            throw new IllegalArgumentException("Order not found in your account");
        }
        return order;
    }

    public Payment pay(String orderId) {
        Order order = getOwnOrder(orderId);
        return processor.pay(order);
    }

    public List<Order> myOrders() {
        String userId = users.currentUser().getId();
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getUserId().equals(userId)) {
                result.add(order);
            }
        }
        return List.copyOf(result);
    }

    public List<Payment> paymentHistory(String orderId) {
        getOwnOrder(orderId);
        return processor.history(orderId);
    }

    public List<Order> allOrders(OrderStatus status) {
        users.requireAdmin();
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (status == null || order.getStatus() == status) {
                result.add(order);
            }
        }
        return List.copyOf(result);
    }

    public boolean hasPurchased(String userId, String productId) {
        for (Order order : orders.values()) {
            if (order.getUserId().equals(userId) && order.getStatus() == OrderStatus.PAID) {
                for (OrderItem item : order.getItems()) {
                    if (item.productId().equals(productId)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int soldQuantity(String productId) {
        int quantity = 0;
        for (Order order : orders.values()) {
            if (order.getStatus() == OrderStatus.PAID) {
                for (OrderItem item : order.getItems()) {
                    if (item.productId().equals(productId)) {
                        quantity = Math.addExact(quantity, item.quantity());
                    }
                }
            }
        }
        return quantity;
    }
}
