
package tech.kood.rentaltracker.model;

import java.math.BigDecimal;
import java.util.UUID;

public record Rental(
        UUID id,
        UUID ownerId,
        String propertyName,
        String unitNumber,
        BigDecimal monthlyRent
) {
    public Rental {
        if (id == null) {
            throw new IllegalArgumentException("Rental ID cannot be null.");
        }

        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null.");
        }

        if (propertyName == null || propertyName.isBlank()) {
            throw new IllegalArgumentException("Property name cannot be empty.");
        }

        if (unitNumber == null || unitNumber.isBlank()) {
            throw new IllegalArgumentException("Unit number cannot be empty.");
        }

        if (monthlyRent == null || monthlyRent.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monthly rent must be greater than zero.");
        }
    }

    public static Rental create(
            UUID ownerId,
            String propertyName,
            String unitNumber,
            BigDecimal monthlyRent
    ) {
        return new Rental(
                UUID.randomUUID(),
                ownerId,
                propertyName,
                unitNumber,
                monthlyRent
        );
    }
}
