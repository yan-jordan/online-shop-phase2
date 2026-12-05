package shop.service;

import java.util.Comparator;
import java.util.List;
import shop.model.Product;
import shop.model.ProductFilter;
import shop.model.SortOrder;

public final class CatalogService {
    private final ProductService products;
    private final ReviewService reviews;
    private final OrderService orders;

    public CatalogService(ProductService products, ReviewService reviews, OrderService orders) {
        this.products = products;
        this.reviews = reviews;
        this.orders = orders;
    }

    public List<Product> browse(ProductFilter filter, SortOrder sortOrder) {
        List<Product> result = products.search(filter);
        if (filter.minRating() != null) {
            result.removeIf(product -> reviews.averageRating(product.getId()) < filter.minRating());
        }
        Comparator<Product> comparator = switch (sortOrder) {
            case CHEAPEST -> Comparator.comparing(product -> product.getDetails().price().amount());
            case MOST_EXPENSIVE -> Comparator.comparing(
                    (Product product) -> product.getDetails().price().amount()).reversed();
            case NEWEST -> Comparator.comparingLong(Product::getCreatedOrder).reversed();
            case POPULAR -> Comparator.comparingInt(
                    (Product product) -> orders.soldQuantity(product.getId())).reversed();
            case TOP_RATED -> Comparator.comparingDouble(
                    (Product product) -> reviews.averageRating(product.getId())).reversed();
        };
        result.sort(comparator);
        return List.copyOf(result);
    }
}
