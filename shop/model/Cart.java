package shop.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Cart {
    private final String userId;
    private final Map<String, Integer> quantities = new LinkedHashMap<>();

    public Cart(String userId) {
        this.userId = Checks.text(userId, "User id");
    }

    public String getUserId() {
        return userId;
    }

    public int quantityOf(String productId) {
        return quantities.getOrDefault(productId, 0);
    }

    public void setQuantity(String productId, int quantity) {
        quantities.put(Checks.text(productId, "Product id"), Checks.positive(quantity));
    }

    public void remove(String productId) {
        if (quantities.remove(productId) == null) {
            throw new IllegalArgumentException("Product not in cart");
        }
    }

    public void clear() {
        quantities.clear();
    }

    public Map<String, Integer> getQuantities() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(quantities));
    }
}
