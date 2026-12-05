package shop;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import shop.cli.ShopCli;
import shop.model.Category;
import shop.model.Money;
import shop.model.ProductDetails;
import shop.service.CartService;
import shop.service.CatalogService;
import shop.service.DemoPaymentGateway;
import shop.service.OrderService;
import shop.service.PasswordService;
import shop.service.ProductService;
import shop.service.ReviewService;
import shop.service.UserService;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        UserService users = new UserService(new PasswordService());
        ProductService products = new ProductService(users);
        CartService carts = new CartService(users, products);
        DemoPaymentGateway gateway = new DemoPaymentGateway();
        OrderService orders = new OrderService(users, carts, gateway);
        ReviewService reviews = new ReviewService(users, products, orders);
        CatalogService catalog = new CatalogService(products, reviews, orders);
        users.createAdmin("admin@shop.test", "Admin", "admin123");
        users.login("admin@shop.test", "admin123");
        Category category = products.addCategory("Books");
        products.create(new ProductDetails("Java Book", "Sample book", "Sample",
                new Money(new BigDecimal("100")), category, List.of()), 10);
        users.logout();
        System.out.println("Demo admin: admin@shop.test / admin123");
        new ShopCli(new Scanner(System.in), users, products, carts,
                orders, reviews, catalog, gateway).run();
    }
}
