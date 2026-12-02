
package tech.kood.rentaltracker.service;

import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.repository.RentalRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class RentalService {

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public RentalService() {
        this.rentalRepository = new RentalRepository();
        this.userRepository = new UserRepository();
    }

    public Rental addRental(
            UUID ownerId,
            String propertyName,
            String unitNumber,
            BigDecimal monthlyRent
    ) throws SQLException {

        if (ownerId == null) {
            throw new IllegalArgumentException(
                    "Owner ID cannot be null."
            );
        }

        if (userRepository.findById(ownerId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Owner does not exist."
            );
        }

        Rental rental = Rental.create(
                ownerId,
                propertyName,
                unitNumber,
                monthlyRent
        );

        rentalRepository.save(rental);

        return rental;
    }

    public Rental getRental(
            UUID ownerId,
            UUID rentalId
    ) throws SQLException {

        return rentalRepository.findById(
                ownerId,
                rentalId
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Rental not found for this owner."
                )
        );
    }

    public List<Rental> getRentalsByOwner(
            UUID ownerId
    ) throws SQLException {

        if (ownerId == null) {
            throw new IllegalArgumentException(
                    "Owner ID cannot be null."
            );
        }

        if (userRepository.findById(ownerId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Owner does not exist."
            );
        }

        return rentalRepository.findByOwnerId(ownerId);
    }

    public boolean deleteRental(
            UUID ownerId,
            UUID rentalId
    ) throws SQLException {

        if (ownerId == null || rentalId == null) {
            throw new IllegalArgumentException(
                    "Owner ID and rental ID are required."
            );
        }

        return rentalRepository.deleteById(
                ownerId,
                rentalId
        );
    }
}

