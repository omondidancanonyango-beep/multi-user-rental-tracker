
package tech.kood.rentaltracker.model;

import java.util.UUID;

public record User(
        UUID id,
        String username,
        String email
) {
    public User {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null.");
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
    }

    public static User create(String username, String email) {
        return new User(UUID.randomUUID(), username, email);
    }
}
