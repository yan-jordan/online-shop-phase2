package shop.model;

public record Category(String id, String name, boolean active) {
    public Category {
        id = Checks.text(id, "Category id");
        name = Checks.text(name, "Category name");
    }
}
