package shop.model;

import java.util.Objects;

public record OrderItem(String productId, String productName, Money unitPrice, int quantity) {
    public OrderItem {
        productId = Checks.text(productId, "Product id");
        productName = Checks.text(productName, "Product name");
        unitPrice = Objects.requireNonNull(unitPrice);
        quantity = Checks.positive(quantity);
    }

    public Money total() {
        return unitPrice.multiply(quantity);
    }
}
