package shop.service;

import java.util.UUID;
import shop.model.Money;
import shop.model.Payment;
import shop.model.PaymentStatus;

public final class DemoPaymentGateway implements PaymentGateway {
    private PaymentStatus nextStatus = PaymentStatus.SUCCESS;

    public void failNextPayment() {
        nextStatus = PaymentStatus.FAILED;
    }

    public Payment pay(String orderId, Money amount) {
        Payment payment = new Payment(UUID.randomUUID().toString(), orderId, amount, nextStatus);
        nextStatus = PaymentStatus.SUCCESS;
        return payment;
    }
}
