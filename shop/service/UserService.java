package shop.service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import shop.model.Address;
import shop.model.Checks;
import shop.model.Role;
import shop.model.User;

public final class UserService implements CurrentUser, AdminAccess {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final PasswordHasher passwords;
    private final Map<String, String> recoveryTokens = new HashMap<>();
    private String currentUserId;

    public UserService(PasswordHasher passwords) {
        this.passwords = passwords;
    }

    public User register(String login, String fullName, String password) {
        return createUser(login, fullName, password, Role.CUSTOMER);
    }

    public User createAdmin(String login, String fullName, String password) {
        if (!users.isEmpty()) {
            requireAdmin();
        }
        return createUser(login, fullName, password, Role.ADMIN);
    }

    private User createUser(String login, String fullName, String password, Role role) {
        String normalized = Checks.text(login, "Login").toLowerCase(Locale.ROOT);
        if (!normalized.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                && !normalized.matches("[0-9]{10,15}")) {
            throw new IllegalArgumentException("Enter a valid email or phone");
        }
        for (User user : users.values()) {
            if (user.getLogin().equals(normalized)) {
                throw new IllegalArgumentException("Login already registered");
            }
        }
        User user = new User(UUID.randomUUID().toString(), normalized,
                fullName, passwords.hash(password), role);
        users.put(user.getId(), user);
        return user;
    }

    public void login(String login, String password) {
        currentUserId = null;
        String normalized = Checks.text(login, "Login").toLowerCase(Locale.ROOT);
        for (User user : users.values()) {
            if (user.getLogin().equals(normalized)
                    && passwords.matches(password, user.getPasswordHash())) {
                currentUserId = user.getId();
                return;
            }
        }
        throw new IllegalArgumentException("Incorrect login or password");
    }

    public void logout() {
        currentUserId = null;
    }

    public User currentUser() {
        User user = users.get(currentUserId);
        if (user == null) {
            throw new IllegalStateException("Login required");
        }
        return user;
    }

    public void requireAdmin() {
        if (currentUser().getRole() != Role.ADMIN) {
            throw new IllegalStateException("Admin required");
        }
    }

    public void editProfile(String fullName) {
        currentUser().rename(fullName);
    }

    public String addAddress(Address address) {
        String id = UUID.randomUUID().toString();
        currentUser().addAddress(id, address);
        return id;
    }

    public void editAddress(String addressId, Address address) {
        currentUser().editAddress(addressId, address);
    }

    public void removeAddress(String addressId) {
        currentUser().removeAddress(addressId);
    }

    public void setDefaultAddress(String addressId) {
        currentUser().setDefaultAddress(addressId);
    }

    public String requestRecovery(String login) {
        String normalized = Checks.text(login, "Login").toLowerCase(Locale.ROOT);
        for (User user : users.values()) {
            if (user.getLogin().equals(normalized)) {
                String token = UUID.randomUUID().toString();
                recoveryTokens.put(user.getId(), token);
                return token;
            }
        }
        throw new IllegalArgumentException("Account not found");
    }

    public void resetPassword(String token, String password) {
        for (String userId : List.copyOf(recoveryTokens.keySet())) {
            if (recoveryTokens.get(userId).equals(token)) {
                users.get(userId).changePassword(passwords.hash(password));
                recoveryTokens.remove(userId);
                if (userId.equals(currentUserId)) {
                    logout();
                }
                return;
            }
        }
        throw new IllegalArgumentException("Invalid recovery token");
    }
}
