package shop.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import shop.model.Category;
import shop.model.Product;
import shop.model.ProductDetails;
import shop.model.ProductFilter;
import shop.model.StockChange;

public final class ProductService implements ProductReader, ProductSearch {
    private final Map<String, Product> products = new LinkedHashMap<>();
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final List<StockChange> stockChanges = new ArrayList<>();
    private final UserService users;
    private long sequence;

    public ProductService(UserService users) {
        this.users = users;
    }

    public Category addCategory(String name) {
        users.requireAdmin();
        Category category = new Category(UUID.randomUUID().toString(), name, true);
        categories.put(category.id(), category);
        return category;
    }

    public Category getCategory(String id) {
        Category category = categories.get(id);
        if (category == null) {
            throw new IllegalArgumentException("Category not found");
        }
        return category;
    }

    public List<Category> listCategories() {
        List<Category> result = new ArrayList<>();
        for (Category category : categories.values()) {
            if (category.active()) {
                result.add(category);
            }
        }
        return List.copyOf(result);
    }

    public Product create(ProductDetails details, int stock) {
        users.requireAdmin();
        Category category = getCategory(details.category().id());
        if (!category.active() || !category.equals(details.category())) {
            throw new IllegalArgumentException("Invalid or inactive category");
        }
        Product product = new Product(UUID.randomUUID().toString(), details, stock, ++sequence);
        products.put(product.getId(), product);
        return product;
    }

    public void edit(String id, ProductDetails details) {
        users.requireAdmin();
        Category category = getCategory(details.category().id());
        if (!category.active() || !category.equals(details.category())) {
            throw new IllegalArgumentException("Invalid or inactive category");
        }
        get(id).edit(details);
    }

    public void deactivate(String id) {
        users.requireAdmin();
        get(id).deactivate();
    }

    public Product get(String id) {
        Product product = products.get(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }
        return product;
    }

    public Product view(String id) {
        Product product = get(id);
        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is inactive");
        }
        return product;
    }

    public List<Product> inventory() {
        users.requireAdmin();
        return List.copyOf(products.values());
    }

    public void changeStock(String id, int difference) {
        users.requireAdmin();
        Product product = get(id);
        product.changeStock(difference);
        stockChanges.add(new StockChange(id, users.currentUser().getId(),
                difference, product.getStock()));
    }

    public List<StockChange> stockHistory() {
        users.requireAdmin();
        return List.copyOf(stockChanges);
    }

    public List<Product> search(ProductFilter filter) {
        if (filter.categoryId() != null) {
            getCategory(filter.categoryId());
        }
        List<Product> result = new ArrayList<>();
        for (Product product : products.values()) {
            if (matches(product, filter)) {
                result.add(product);
            }
        }
        return result;
    }

    private boolean matches(Product product, ProductFilter filter) {
        ProductDetails details = product.getDetails();
        String text = (details.name() + " " + details.description()).toLowerCase(Locale.ROOT);
        return product.isActive()
                && text.contains(filter.query().toLowerCase(Locale.ROOT))
                && (filter.categoryId() == null
                    || details.category().id().equals(filter.categoryId()))
                && (filter.minPrice() == null
                    || details.price().amount().compareTo(filter.minPrice().amount()) >= 0)
                && (filter.maxPrice() == null
                    || details.price().amount().compareTo(filter.maxPrice().amount()) <= 0)
                && (filter.brand() == null || details.brand().equalsIgnoreCase(filter.brand()))
                && (!filter.availableOnly() || product.getStock() > 0);
    }
}
