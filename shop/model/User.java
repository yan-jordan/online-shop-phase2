package shop.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class User {
    private final String id;
    private final String login;
    private String fullName;
    private String passwordHash;
    private final Role role;
    private final Map<String, Address> addresses = new LinkedHashMap<>();
    private String defaultAddressId;

    public User(String id, String login, String fullName, String passwordHash, Role role) {
        this.id = Checks.text(id, "Id");
        this.login = Checks.text(login, "Login");
        this.fullName = Checks.text(fullName, "Name");
        this.passwordHash = Checks.text(passwordHash, "Password hash");
        this.role = Objects.requireNonNull(role);
    }

    public String getId() {
        return id;
    }
    public String getLogin() {
        return login;
    }
    public String getFullName() {
        return fullName;
    }
    public Role getRole() {
        return role;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public String getDefaultAddressId() {
        return defaultAddressId;
    }

    public void rename(String fullName) {
        this.fullName = Checks.text(fullName, "Name");
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = Checks.text(passwordHash, "Password hash");
    }

    public void addAddress(String addressId, Address address) {
        if (addresses.containsKey(addressId)) {
            throw new IllegalArgumentException("Duplicate address id");
        }
        addresses.put(Checks.text(addressId, "Address id"), Objects.requireNonNull(address));
    }

    public void editAddress(String addressId, Address address) {
        getAddress(addressId);
        addresses.put(addressId, Objects.requireNonNull(address));
    }

    public void removeAddress(String addressId) {
        getAddress(addressId);
        addresses.remove(addressId);
        if (addressId.equals(defaultAddressId)) {
            defaultAddressId = null;
        }
    }

    public void setDefaultAddress(String addressId) {
        getAddress(addressId);
        defaultAddressId = addressId;
    }

    public Address getAddress(String addressId) {
        Address address = addresses.get(addressId);
        if (address == null) {
            throw new IllegalArgumentException("Address not found in your account");
        }
        return address;
    }

    public Map<String, Address> getAddresses() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(addresses));
    }
}
