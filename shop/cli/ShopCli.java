package shop.cli;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import shop.model.Address;
import shop.model.Category;
import shop.model.Money;
import shop.model.Order;
import shop.model.OrderStatus;
import shop.model.Product;
import shop.model.ProductDetails;
import shop.model.ProductFilter;
import shop.model.SortOrder;
import shop.model.User;
import shop.service.CartService;
import shop.service.CatalogService;
import shop.service.DemoPaymentGateway;
import shop.service.OrderService;
import shop.service.ProductService;
import shop.service.ReviewService;
import shop.service.UserService;

public final class ShopCli {
    private final Scanner scanner;
    private final UserService users;
    private final ProductService products;
    private final CartService carts;
    private final OrderService orders;
    private final ReviewService reviews;
    private final CatalogService catalog;
    private final DemoPaymentGateway gateway;

    public ShopCli(Scanner scanner, UserService users, ProductService products,
            CartService carts, OrderService orders, ReviewService reviews,
            CatalogService catalog, DemoPaymentGateway gateway) {
        this.scanner = scanner;
        this.users = users;
        this.products = products;
        this.carts = carts;
        this.orders = orders;
        this.reviews = reviews;
        this.catalog = catalog;
        this.gateway = gateway;
    }

    public void run() {
        printMenu();
        while (scanner.hasNextLine()) {
            String command = scanner.nextLine().trim();
            if (command.equals("0")) {
                return;
            }
            try {
                execute(command);
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (java.util.NoSuchElementException exception) {
                return;
            }
            System.out.println("Command (menu to show commands, 0 to exit):");
        }
    }

    private void printMenu() {
        System.out.println("1 Register | 2 Login | 3 Logout | 4 Request recovery | 5 Reset password");
        System.out.println("6 Profile | 7 Edit profile | 8 Addresses | 9 Add address");
        System.out.println("10 Edit address | 11 Delete address | 12 Default address");
        System.out.println("13 Browse/search/filter/sort | 14 Product details | 15 Categories");
        System.out.println("16 Add to cart | 17 View cart | 18 Change quantity | 19 Remove item");
        System.out.println("20 Clear cart | 21 Place order | 22 Pay | 23 My orders | 24 Order details");
        System.out.println("25 Inventory | 26 Change stock | 27 Review | 28 Rate | 29 Read reviews");
        System.out.println("30 Create product | 31 Edit product | 32 Deactivate | 33 All orders");
        System.out.println("34 Add category | 35 Fail next payment (demo) | 36 Stock history");
        System.out.println("37 Payment history | 0 Exit | menu Show menu");
        System.out.println("Command:");
    }

    private void execute(String command) {
        switch (command) {
            case "menu" -> printMenu();
            case "1" -> System.out.println(users.register(
                    ask("Email or phone"), ask("Full name"), ask("Password")).getId());
            case "2" -> users.login(ask("Email or phone"), ask("Password"));
            case "3" -> users.logout();
            case "4" -> System.out.println("DEMO recovery token: "
                    + users.requestRecovery(ask("Registered email or phone")));
            case "5" -> users.resetPassword(ask("Recovery token"), ask("New password"));
            case "6" -> printProfile();
            case "7" -> users.editProfile(ask("New full name"));
            case "8" -> users.currentUser().getAddresses().forEach(
                    (id, address) -> System.out.println(id + " " + address));
            case "9" -> System.out.println(users.addAddress(readAddress()));
            case "10" -> users.editAddress(ask("Address id"), readAddress());
            case "11" -> users.removeAddress(ask("Address id"));
            case "12" -> users.setDefaultAddress(ask("Address id"));
            case "13" -> browse();
            case "14" -> printProductDetails();
            case "15" -> products.listCategories().forEach(System.out::println);
            case "16" -> carts.addProduct(ask("Product id"), readInt("Quantity"));
            case "17" -> printCart();
            case "18" -> carts.changeQuantity(ask("Product id"), readInt("Quantity"));
            case "19" -> carts.removeProduct(ask("Product id"));
            case "20" -> carts.clear();
            case "21" -> printOrder(orders.placeOrder(ask("Address id")));
            case "22" -> System.out.println(orders.pay(ask("Order id")));
            case "23" -> orders.myOrders().forEach(this::printOrder);
            case "24" -> printOrder(orders.getOwnOrder(ask("Order id")));
            case "25" -> products.inventory().forEach(this::printProduct);
            case "26" -> products.changeStock(ask("Product id"), readInt("Signed stock change"));
            case "27" -> reviews.addReview(ask("Product id"), ask("Review text"));
            case "28" -> reviews.rate(ask("Product id"), readInt("Score 1 to 5"));
            case "29" -> reviews.publicReviews(ask("Product id")).forEach(System.out::println);
            case "30" -> printProduct(products.create(readProductDetails(), readInt("Stock")));
            case "31" -> products.edit(ask("Product id"), readProductDetails());
            case "32" -> products.deactivate(ask("Product id"));
            case "33" -> listAllOrders();
            case "34" -> System.out.println(products.addCategory(ask("Category name")));
            case "35" -> gateway.failNextPayment();
            case "36" -> products.stockHistory().forEach(System.out::println);
            case "37" -> orders.paymentHistory(ask("Order id")).forEach(System.out::println);
            default -> throw new IllegalArgumentException("Unknown command");
        }
    }

    private String ask(String label) {
        System.out.println(label + ":");
        return scanner.nextLine().trim();
    }

    private int readInt(String label) {
        return Integer.parseInt(ask(label));
    }

    private Money readMoney(String label) {
        return new Money(new BigDecimal(ask(label)));
    }

    private String optional(String label) {
        String value = ask(label + " (blank for all)");
        return value.isBlank() ? null : value;
    }

    private Money optionalMoney(String label) {
        String value = optional(label);
        return value == null ? null : new Money(new BigDecimal(value));
    }

    private Address readAddress() {
        return new Address(ask("Receiver"), ask("Phone"), ask("Country (optional)"),
                ask("City"), ask("Street"), ask("Postal code (optional)"), ask("Title (optional)"));
    }

    private ProductDetails readProductDetails() {
        String name = ask("Name");
        String description = ask("Description");
        String brand = ask("Brand");
        Money price = readMoney("Price");
        Category category = products.getCategory(ask("Category id"));
        String imageInput = ask("Image paths separated by commas (optional)");
        List<String> images = imageInput.isBlank() ? List.of() : List.of(imageInput.split(","));
        return new ProductDetails(name, description, brand, price, category, images);
    }

    private void browse() {
        String query = ask("Search text (blank for all)");
        String categoryId = optional("Category id");
        Money min = optionalMoney("Minimum price");
        Money max = optionalMoney("Maximum price");
        String brand = optional("Brand");
        String rating = optional("Minimum rating 1 to 5");
        String available = ask("Only available products? y/n");
        if (!available.equals("y") && !available.equals("n")) {
            throw new IllegalArgumentException("Enter y or n");
        }
        ProductFilter filter = new ProductFilter(query, categoryId, min, max, brand,
                rating == null ? null : Integer.valueOf(rating), available.equals("y"));
        SortOrder sort = SortOrder.valueOf(ask(
                "CHEAPEST/MOST_EXPENSIVE/NEWEST/POPULAR/TOP_RATED").toUpperCase(Locale.ROOT));
        List<Product> result = catalog.browse(filter, sort);
        if (result.isEmpty()) {
            System.out.println("No matching products");
        }
        result.forEach(this::printProduct);
    }

    private void printProduct(Product product) {
        System.out.println(product.getId() + " | " + product.getDetails().name()
                + " | price=" + product.getDetails().price() + " | stock=" + product.getStock()
                + " | active=" + product.isActive());
    }

    private void printProductDetails() {
        Product product = products.view(ask("Product id"));
        printProduct(product);
        System.out.println(product.getDetails());
        System.out.println("Rating: " + reviews.averageRating(product.getId()));
        reviews.publicReviews(product.getId()).forEach(System.out::println);
    }

    private void printProfile() {
        User user = users.currentUser();
        System.out.println(user.getFullName() + " | " + user.getLogin() + " | " + user.getRole());
        System.out.println("Default address: " + user.getDefaultAddressId());
    }

    private void printCart() {
        carts.items().forEach(System.out::println);
        System.out.println("Total: " + carts.total());
    }

    private void printOrder(Order order) {
        System.out.println(order.getId() + " | " + order.getStatus() + " | total=" + order.getTotal());
        System.out.println(order.getAddress());
        order.getItems().forEach(System.out::println);
    }

    private void listAllOrders() {
        String status = optional("PENDING or PAID");
        orders.allOrders(status == null ? null : OrderStatus.valueOf(
                status.toUpperCase(Locale.ROOT))).forEach(this::printOrder);
    }
}
