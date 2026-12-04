package shop.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import shop.model.Cart;
import shop.model.Checks;
import shop.model.Money;
import shop.model.OrderItem;
import shop.model.Product;

public final class CartService implements CheckoutItems {
    private final Map<String, Cart> carts = new HashMap<>();
    private final CurrentUser users;
    private final ProductReader products;

    public CartService(CurrentUser users, ProductReader products) {
        this.users = users;
        this.products = products;
    }

    private Cart currentCart() {
        String userId = users.currentUser().getId();
        return carts.computeIfAbsent(userId, Cart::new);
    }

    public void addProduct(String productId, int quantity) {
        Checks.positive(quantity);
        Cart cart = currentCart();
        int total = Math.addExact(cart.quantityOf(productId), quantity);
        products.view(productId).requireAvailable(total);
        cart.setQuantity(productId, total);
    }

    public void changeQuantity(String productId, int quantity) {
        Cart cart = currentCart();
        if (cart.quantityOf(productId) == 0) {
            throw new IllegalArgumentException("Product not in cart");
        }
        products.view(productId).requireAvailable(quantity);
        cart.setQuantity(productId, quantity);
    }

    public void removeProduct(String productId) {
        currentCart().remove(productId);
    }

    public void clear() {
        currentCart().clear();
    }

    public List<OrderItem> items() {
        List<OrderItem> result = new ArrayList<>();
        for (Map.Entry<String, Integer> line : currentCart().getQuantities().entrySet()) {
            Product product = products.get(line.getKey());
            result.add(new OrderItem(product.getId(), product.getDetails().name(),
                    product.getDetails().price(), line.getValue()));
        }
        return List.copyOf(result);
    }

    public Money total() {
        Money sum = new Money(BigDecimal.ZERO);
        for (OrderItem item : items()) {
            sum = sum.add(item.total());
        }
        return sum;
    }

    public List<OrderItem> checkoutItems() {
        List<OrderItem> result = items();
        if (result.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        for (OrderItem item : result) {
            products.view(item.productId()).requireAvailable(item.quantity());
        }
        return result;
    }
}
