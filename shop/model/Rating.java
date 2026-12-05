package shop.model;

public record Rating(String userId, String productId, int score) {
    public Rating {
        userId = Checks.text(userId, "User id");
        productId = Checks.text(productId, "Product id");
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating must be 1 to 5");
        }
    }
}
