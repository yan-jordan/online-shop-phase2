package shop.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import shop.model.Rating;
import shop.model.Review;

public final class ReviewService implements RatingReader {
    private final List<Review> reviews = new ArrayList<>();
    private final List<Rating> ratings = new ArrayList<>();
    private final CurrentUser users;
    private final ProductReader products;
    private final PurchaseHistory orders;

    public ReviewService(CurrentUser users, ProductReader products, PurchaseHistory orders) {
        this.users = users;
        this.products = products;
        this.orders = orders;
    }

    private String requireBuyer(String productId) {
        products.get(productId);
        String userId = users.currentUser().getId();
        if (!orders.hasPurchased(userId, productId)) {
            throw new IllegalStateException("Purchase required");
        }
        return userId;
    }

    public void addReview(String productId, String text) {
        String userId = requireBuyer(productId);
        reviews.add(new Review(UUID.randomUUID().toString(), userId, productId, text));
    }

    public void rate(String productId, int score) {
        String userId = requireBuyer(productId);
        Rating rating = new Rating(userId, productId, score);
        ratings.removeIf(old -> old.userId().equals(userId) && old.productId().equals(productId));
        ratings.add(rating);
    }

    public List<String> publicReviews(String productId) {
        products.view(productId);
        List<String> result = new ArrayList<>();
        for (Review review : reviews) {
            if (review.productId().equals(productId)) {
                result.add(review.text());
            }
        }
        return List.copyOf(result);
    }

    public double averageRating(String productId) {
        int sum = 0;
        int count = 0;
        for (Rating rating : ratings) {
            if (rating.productId().equals(productId)) {
                sum += rating.score();
                count++;
            }
        }
        return count == 0 ? 0 : (double) sum / count;
    }
}
