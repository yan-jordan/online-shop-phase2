package shop.model;

public record ProductFilter(String query, String categoryId, Money minPrice,
        Money maxPrice, String brand, Integer minRating, boolean availableOnly) {
    public static final int MAX_QUERY_LENGTH = 100;

    public ProductFilter {
        query = query == null ? "" : query.trim();
        if (query.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException("Search text too long");
        }
        if (minPrice != null && maxPrice != null
                && minPrice.amount().compareTo(maxPrice.amount()) > 0) {
            throw new IllegalArgumentException("Invalid price range");
        }
        if (minRating != null && (minRating < 1 || minRating > 5)) {
            throw new IllegalArgumentException("Rating must be 1 to 5");
        }
    }
}
