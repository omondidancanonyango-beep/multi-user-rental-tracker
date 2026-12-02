
package tech.kood.rentaltracker.model;

import java.util.UUID;

public record Tenant(
        UUID id,
        UUID ownerId,
        String fullName,
        String phoneNumber,
        String email
) {
    public Tenant {
        if (id == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null.");
        }

        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null.");
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Tenant name cannot be empty.");
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
    }

    public static Tenant create(
            UUID ownerId,
            String fullName,
            String phoneNumber,
            String email
    ) {
        return new Tenant(
                UUID.randomUUID(),
                ownerId,
                fullName,
                phoneNumber,
                email
        );
    }
}
