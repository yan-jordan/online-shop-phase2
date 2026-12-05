package shop.service;

import shop.model.Money;
import shop.model.Payment;

public interface PaymentGateway {
    Payment pay(String orderId, Money amount);
}
