package shop.model;

public final class Checks {
    private Checks() {
    }

    public static String text(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }

    public static int positive(int value) {
        if (value < 1) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        return value;
    }
}
