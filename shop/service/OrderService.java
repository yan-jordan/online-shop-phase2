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

public final class OrderService {
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final List<Payment> payments = new ArrayList<>();
    private final Set<String> processedPayments = new HashSet<>();
    private final UserService users;
    private final CartService carts;
    private final PaymentGateway gateway;

    public OrderService(UserService users, CartService carts, PaymentGateway gateway) {
        this.users = users;
        this.carts = carts;
        this.gateway = gateway;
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
        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("Order already paid");
        }
        Payment payment = gateway.pay(orderId, order.getTotal());
        if (payment == null || !payment.orderId().equals(orderId)
                || !payment.amount().equals(order.getTotal())) {
            throw new IllegalStateException("Payment data mismatch");
        }
        if (processedPayments.contains(payment.id())) {
            throw new IllegalStateException("Duplicate payment result");
        }
        processedPayments.add(payment.id());
        payments.add(payment);
        if (payment.status() == PaymentStatus.SUCCESS) {
            order.markPaid();
        }
        return payment;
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
        List<Payment> result = new ArrayList<>();
        for (Payment payment : payments) {
            if (payment.orderId().equals(orderId)) {
                result.add(payment);
            }
        }
        return List.copyOf(result);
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
