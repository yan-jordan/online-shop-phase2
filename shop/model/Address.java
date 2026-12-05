package shop.model;

public record Address(String receiver, String phone, String country,
        String city, String street, String postalCode, String title) {
    public Address {
        receiver = Checks.text(receiver, "Receiver");
        phone = Checks.text(phone, "Phone");
        city = Checks.text(city, "City");
        street = Checks.text(street, "Street");
        country = country == null ? "" : country.trim();
        postalCode = postalCode == null ? "" : postalCode.trim();
        title = title == null ? "" : title.trim();
    }
}
