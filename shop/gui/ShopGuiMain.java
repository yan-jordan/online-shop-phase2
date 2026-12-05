package shop.gui;

import java.math.BigDecimal;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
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

public final class ShopGuiMain {
    private ShopGuiMain() {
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
        products.create(new ProductDetails("Java Book",
                "راهنمای روشن و کاربردی برای یادگیری زبان برنامه‌نویسی جاوا",
                "Sample", new Money(new BigDecimal("100")), category,
                List.of("assets/products/java-book.jpg")), 10);
        users.logout();

        ShopContext context = new ShopContext(users, products, carts, orders, reviews, catalog, gateway);

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            GuiTheme.applyUiDefaults();
            MainFrame frame = new MainFrame(context);
            frame.setVisible(true);
        });
    }
}
