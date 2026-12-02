
package tech.kood.rentaltracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record Payment(
        UUID id,
        UUID ownerId,
        UUID tenancyId,
        BigDecimal amount,
        LocalDate paymentDate,
        String paymentMethod,
        String reference
) {
    public Payment {
        if (id == null) {
            throw new IllegalArgumentException("Payment ID cannot be null.");
        }

        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null.");
        }

        if (tenancyId == null) {
            throw new IllegalArgumentException("Tenancy ID cannot be null.");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        if (paymentDate == null) {
            throw new IllegalArgumentException("Payment date cannot be null.");
        }

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method cannot be empty.");
        }
    }

    public static Payment create(
            UUID ownerId,
            UUID tenancyId,
            BigDecimal amount,
            LocalDate paymentDate,
            String paymentMethod,
            String reference
    ) {
        return new Payment(
                UUID.randomUUID(),
                ownerId,
                tenancyId,
                amount,
                paymentDate,
                paymentMethod,
                reference
        );
    }
}
