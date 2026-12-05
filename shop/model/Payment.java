package shop.model;

import java.util.Objects;

public record Payment(String id, String orderId, Money amount, PaymentStatus status) {
    public Payment {
        id = Checks.text(id, "Payment id");
        orderId = Checks.text(orderId, "Order id");
        amount = Objects.requireNonNull(amount);
        status = Objects.requireNonNull(status);
    }
}
