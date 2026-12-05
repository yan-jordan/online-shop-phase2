package shop.model;

public record Review(String id, String userId, String productId, String text) {
    public static final int MAX_TEXT_LENGTH = 1000;

    public Review {
        id = Checks.text(id, "Review id");
        userId = Checks.text(userId, "User id");
        productId = Checks.text(productId, "Product id");
        text = Checks.text(text, "Review");
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Review too long");
        }
    }
}
