package shop.model;

public record StockChange(String productId, String adminId, int difference, int stockAfter) {
    public StockChange {
        productId = Checks.text(productId, "Product id");
        adminId = Checks.text(adminId, "Admin id");
        if (stockAfter < 0) {
            throw new IllegalArgumentException("Negative stock");
        }
    }
}
