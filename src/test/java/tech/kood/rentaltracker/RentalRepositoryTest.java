
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.RentalRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RentalRepositoryTest {

    private final RentalRepository rentalRepository =
            new RentalRepository();

    private final UserRepository userRepository =
            new UserRepository();

    private User createOwner() throws SQLException {
        User owner = User.create(
                "owner_" + UUID.randomUUID(),
                UUID.randomUUID() + "@example.com"
        );

        userRepository.save(owner);
        return owner;
    }

    @Test
    void saveAndFindRentalById() throws SQLException {
        User owner = createOwner();

        Rental rental = Rental.create(
                owner.id(),
                "Sunrise Apartments",
                "A1",
                new BigDecimal("15000")
        );

        rentalRepository.save(rental);

        var result = rentalRepository.findById(
                owner.id(),
                rental.id()
        );

        assertTrue(result.isPresent());
        assertEquals(rental, result.get());
    }

    @Test
    void findRentalsByOwnerId() throws SQLException {
        User owner = createOwner();

        Rental firstRental = Rental.create(
                owner.id(),
                "Sunrise Apartments",
                "A1",
                new BigDecimal("15000")
        );

        Rental secondRental = Rental.create(
                owner.id(),
                "Sunrise Apartments",
                "A2",
                new BigDecimal("18000")
        );

        rentalRepository.save(firstRental);
        rentalRepository.save(secondRental);

        var rentals = rentalRepository.findByOwnerId(owner.id());

        assertEquals(2, rentals.size());
        assertTrue(rentals.contains(firstRental));
        assertTrue(rentals.contains(secondRental));
    }

    @Test
    void ownerCannotRetrieveAnotherOwnersRental()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Rental rental = Rental.create(
                ownerA.id(),
                "Green Gardens",
                "B1",
                new BigDecimal("20000")
        );

        rentalRepository.save(rental);

        var result = rentalRepository.findById(
                ownerB.id(),
                rental.id()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void deleteRentalByOwnerId() throws SQLException {
        User owner = createOwner();

        Rental rental = Rental.create(
                owner.id(),
                "Blue Apartments",
                "C1",
                new BigDecimal("12000")
        );

        rentalRepository.save(rental);

        boolean deleted = rentalRepository.deleteById(
                owner.id(),
                rental.id()
        );

        assertTrue(deleted);

        assertTrue(
                rentalRepository.findById(
                        owner.id(),
                        rental.id()
                ).isEmpty()
        );
    }

    @Test
    void ownerCannotDeleteAnotherOwnersRental()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Rental rental = Rental.create(
                ownerA.id(),
                "Palm Estate",
                "D1",
                new BigDecimal("25000")
        );

        rentalRepository.save(rental);

        boolean deleted = rentalRepository.deleteById(
                ownerB.id(),
                rental.id()
        );

        assertFalse(deleted);

        assertTrue(
                rentalRepository.findById(
                        ownerA.id(),
                        rental.id()
                ).isPresent()
        );
    }
}

