package shop.service;

import java.util.Comparator;
import java.util.List;
import shop.model.Product;
import shop.model.ProductFilter;
import shop.model.SortOrder;

public final class CatalogService {
    private final ProductSearch products;
    private final RatingReader reviews;
    private final SalesMetrics orders;
    private final java.util.Map<SortOrder, Comparator<Product>> strategies;

    public CatalogService(ProductSearch products, RatingReader reviews, SalesMetrics orders) {
        this.products = products;
        this.reviews = reviews;
        this.orders = orders;
        strategies = java.util.Map.of(
            SortOrder.CHEAPEST, Comparator.comparing(p -> p.getDetails().price().amount()),
            SortOrder.MOST_EXPENSIVE, Comparator.comparing((Product p) -> p.getDetails().price().amount()).reversed(),
            SortOrder.NEWEST, Comparator.comparingLong(Product::getCreatedOrder).reversed(),
            SortOrder.POPULAR, Comparator.comparingInt((Product p) -> orders.soldQuantity(p.getId())).reversed(),
            SortOrder.TOP_RATED, Comparator.comparingDouble((Product p) -> reviews.averageRating(p.getId())).reversed());
    }

    public List<Product> browse(ProductFilter filter, SortOrder sortOrder) {
        List<Product> result = products.search(filter);
        if (filter.minRating() != null) {
            result.removeIf(product -> reviews.averageRating(product.getId()) < filter.minRating());
        }
        Comparator<Product> comparator = strategies.get(sortOrder);
        result.sort(comparator);
        return List.copyOf(result);
    }
}
