package shop.service;

public interface PurchaseHistory {
    boolean hasPurchased(String userId, String productId);
}
