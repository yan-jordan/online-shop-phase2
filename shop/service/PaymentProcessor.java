package shop.service;
import java.util.*;
import shop.model.*;
final class PaymentProcessor {
    private final PaymentGateway gateway;
    private final List<Payment> payments = new ArrayList<>();
    private final Set<String> processedPayments = new HashSet<>();
    PaymentProcessor(PaymentGateway gateway) { this.gateway = gateway; }
    Payment pay(Order order) {
        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("Order already paid");
        }
        Payment payment = gateway.pay(order.getId(), order.getTotal());
        if (payment == null || !payment.orderId().equals(order.getId())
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
    List<Payment> history(String orderId) {
        return payments.stream().filter(p -> p.orderId().equals(orderId)).toList();
    }
}
