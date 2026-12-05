package shop.model;

import java.util.List;
import java.util.Objects;

public record ProductDetails(String name, String description, String brand,
        Money price, Category category, List<String> images) {
    public ProductDetails {
        name = Checks.text(name, "Product name");
        description = description == null ? "" : description;
        brand = brand == null ? "" : brand;
        price = Objects.requireNonNull(price);
        category = Objects.requireNonNull(category);
        images = List.copyOf(images);
    }
}
