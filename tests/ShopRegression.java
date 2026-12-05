import java.math.BigDecimal;
import java.util.List;
import shop.model.*;
import shop.service.*;

public final class ShopRegression {
    private static int checks;

    public static void main(String[] args) {
        UserService users = new UserService(new PasswordService());
        ProductService products = new ProductService(users);
        CartService carts = new CartService(users, products);
        DemoPaymentGateway gateway = new DemoPaymentGateway();
        OrderService orders = new OrderService(users, carts, gateway);
        ReviewService reviews = new ReviewService(users, products, orders);
        CatalogService catalog = new CatalogService(products, reviews, orders);

        users.createAdmin("admin@example.test", "Test Admin", "test-password");
        rejects(() -> users.login("admin@example.test", "wrong-password"));
        users.login("admin@example.test", "test-password");
        Category category = products.addCategory("Books");
        Money price = new Money(new BigDecimal("100"));
        Product book = products.create(new ProductDetails(
                "Java", "Programming", "Test", price, category, List.of()), 10);
        products.changeStock(book.getId(), 1);
        check(book.getStock() == 11 && products.stockHistory().size() == 1, "stock history");
        users.logout();
        users.register("buyer@example.test", "Test Buyer", "test-password");
        users.login("buyer@example.test", "test-password");
        rejects(() -> products.changeStock(book.getId(), 1));
        rejects(() -> orders.allOrders(null));

        String address = users.addAddress(new Address(
                "Test Buyer", "09123456789", "Iran", "Tehran", "Example St", "", "Home"));
        rejects(() -> orders.placeOrder(address));
        rejects(() -> carts.addProduct(book.getId(), 12));
        carts.addProduct(book.getId(), 1);
        carts.changeQuantity(book.getId(), 2);
        check(carts.items().get(0).quantity() == 2, "cart quantity");
        check(carts.total().equals(price.add(price)), "cart total");
        Order order = orders.placeOrder(address);
        check(order.getStatus() == OrderStatus.PENDING, "new order status");
        rejects(() -> reviews.rate(book.getId(), 4));
        gateway.failNextPayment();
        check(orders.pay(order.getId()).status() == PaymentStatus.FAILED, "failed payment");
        check(order.getStatus() == OrderStatus.PENDING, "retry remains possible");
        check(orders.pay(order.getId()).status() == PaymentStatus.SUCCESS, "successful retry");
        check(order.getStatus() == OrderStatus.PAID, "paid order status");
        rejects(() -> orders.pay(order.getId()));
        check(orders.paymentHistory(order.getId()).size() == 2, "payment history");
        check(orders.myOrders().equals(List.of(order)), "own order history");
        check(orders.soldQuantity(book.getId()) == 2, "sales quantity");
        reviews.addReview(book.getId(), "Helpful book");
        reviews.rate(book.getId(), 4);
        reviews.rate(book.getId(), 5);
        check(reviews.publicReviews(book.getId()).equals(List.of("Helpful book")), "review text");
        check(reviews.averageRating(book.getId()) == 5, "one rating per buyer and product");
        check(catalog.browse(new ProductFilter("Java", category.id(), price, price, "Test", 5, true),
                SortOrder.TOP_RATED).equals(List.of(book)), "catalog filters");
        check(catalog.browse(new ProductFilter("Missing", null, null, null, null, null, false),
                SortOrder.CHEAPEST).isEmpty(), "nonmatching query");

        users.logout();
        users.register("other@example.test", "Other Customer", "test-password");
        users.login("other@example.test", "test-password");
        rejects(() -> orders.getOwnOrder(order.getId()));
        rejects(() -> orders.paymentHistory(order.getId()));
        rejects(() -> orders.placeOrder(address));
        check(orders.myOrders().isEmpty() && carts.items().isEmpty(), "customer isolation");
        System.out.println("Passed " + checks + " regression checks");
    }

    private static void check(boolean condition, String scenario) {
        if (!condition) {
            throw new AssertionError(scenario);
        }
        checks++;
    }

    private static void rejects(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException expected) {
            checks++;
            return;
        }
        throw new AssertionError("Expected action to be rejected");
    }
}
