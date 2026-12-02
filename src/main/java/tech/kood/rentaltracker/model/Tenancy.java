
package tech.kood.rentaltracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record Tenancy(
        UUID id,
        UUID ownerId,
        UUID rentalId,
        UUID tenantId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal monthlyRent
) {

    public Tenancy {
        if (id == null) {
            throw new IllegalArgumentException(
                    "Tenancy ID cannot be null."
            );
        }

        if (ownerId == null) {
            throw new IllegalArgumentException(
                    "Owner ID cannot be null."
            );
        }

        if (rentalId == null) {
            throw new IllegalArgumentException(
                    "Rental ID cannot be null."
            );
        }

        if (tenantId == null) {
            throw new IllegalArgumentException(
                    "Tenant ID cannot be null."
            );
        }

        if (startDate == null) {
            throw new IllegalArgumentException(
                    "Start date cannot be null."
            );
        }

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot precede start date."
            );
        }

        if (monthlyRent == null
                || monthlyRent.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Monthly rent must be greater than zero."
            );
        }
    }

    public static Tenancy create(
            UUID ownerId,
            UUID rentalId,
            UUID tenantId,
            LocalDate startDate,
            BigDecimal monthlyRent
    ) {
        return new Tenancy(
                UUID.randomUUID(),
                ownerId,
                rentalId,
                tenantId,
                startDate,
                null,
                monthlyRent
        );
    }

    public boolean isActive() {
        return endDate == null
                || !endDate.isBefore(LocalDate.now());
    }

    public Tenancy end(LocalDate terminationDate) {
        if (terminationDate == null) {
            throw new IllegalArgumentException(
                    "Termination date cannot be null."
            );
        }

        if (terminationDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Termination date cannot precede start date."
            );
        }

        return new Tenancy(
                id,
                ownerId,
                rentalId,
                tenantId,
                startDate,
                terminationDate,
                monthlyRent
        );
    }
}

