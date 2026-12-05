package shop.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import shop.model.Role;
import shop.model.User;
import shop.service.CartService;
import shop.service.CatalogService;
import shop.service.DemoPaymentGateway;
import shop.service.OrderService;
import shop.service.ProductService;
import shop.service.ReviewService;
import shop.service.UserService;

public final class ShopContext {
    private final UserService users;
    private final ProductService products;
    private final CartService carts;
    private final OrderService orders;
    private final ReviewService reviews;
    private final CatalogService catalog;
    private final DemoPaymentGateway gateway;
    private final List<Runnable> listeners = new ArrayList<>();

    public ShopContext(UserService users, ProductService products, CartService carts,
            OrderService orders, ReviewService reviews, CatalogService catalog,
            DemoPaymentGateway gateway) {
        this.users = users;
        this.products = products;
        this.carts = carts;
        this.orders = orders;
        this.reviews = reviews;
        this.catalog = catalog;
        this.gateway = gateway;
    }

    public UserService users() {
        return users;
    }

    public ProductService products() {
        return products;
    }

    public CartService carts() {
        return carts;
    }

    public OrderService orders() {
        return orders;
    }

    public ReviewService reviews() {
        return reviews;
    }

    public CatalogService catalog() {
        return catalog;
    }

    public DemoPaymentGateway gateway() {
        return gateway;
    }

    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    public void notifyChanged() {
        for (Runnable listener : List.copyOf(listeners)) {
            listener.run();
        }
    }

    public Optional<User> currentUser() {
        try {
            return Optional.of(users.currentUser());
        } catch (IllegalStateException exception) {
            return Optional.empty();
        }
    }

    public boolean isLoggedIn() {
        return currentUser().isPresent();
    }

    public boolean isAdmin() {
        return currentUser().map(user -> user.getRole() == Role.ADMIN).orElse(false);
    }

    public int cartItemCount() {
        if (!isLoggedIn()) {
            return 0;
        }
        try {
            return carts.items().stream().mapToInt(item -> item.quantity()).sum();
        } catch (RuntimeException exception) {
            return 0;
        }
    }

    public void runService(Runnable action, Consumer<String> onError) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException | ArithmeticException exception) {
            onError.accept(GuiTexts.translate(exception.getMessage()));
        }
    }
}
