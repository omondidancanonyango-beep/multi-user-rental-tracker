
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.UserRepository;
import tech.kood.rentaltracker.service.RentalService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RentalServiceTest {

    private final RentalService rentalService =
            new RentalService();

    private final UserRepository userRepository =
            new UserRepository();

    private User createOwner() throws SQLException {
        User owner = User.create(
                "service_owner_" + UUID.randomUUID(),
                UUID.randomUUID() + "@example.com"
        );

        userRepository.save(owner);
        return owner;
    }

    @Test
    void addRentalSuccessfully() throws SQLException {
        User owner = createOwner();

        var rental = rentalService.addRental(
                owner.id(),
                "Sunrise Apartments",
                "A1",
                new BigDecimal("15000")
        );

        assertNotNull(rental);
        assertEquals(owner.id(), rental.ownerId());
        assertEquals("Sunrise Apartments", rental.propertyName());
        assertEquals("A1", rental.unitNumber());
        assertEquals(
                new BigDecimal("15000"),
                rental.monthlyRent()
        );
    }

    @Test
    void cannotAddRentalForNonexistentOwner() {
        UUID nonexistentOwner = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.addRental(
                        nonexistentOwner,
                        "Unknown Apartments",
                        "A1",
                        new BigDecimal("15000")
                )
        );
    }

    @Test
    void getRentalSuccessfully() throws SQLException {
        User owner = createOwner();

        var created = rentalService.addRental(
                owner.id(),
                "Green Estate",
                "B1",
                new BigDecimal("20000")
        );

        var retrieved = rentalService.getRental(
                owner.id(),
                created.id()
        );

        assertEquals(created, retrieved);
    }

    @Test
    void cannotGetRentalOwnedByAnotherUser()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        var rental = rentalService.addRental(
                ownerA.id(),
                "Palm Apartments",
                "C1",
                new BigDecimal("25000")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.getRental(
                        ownerB.id(),
                        rental.id()
                )
        );
    }

    @Test
    void getRentalsByOwnerSuccessfully()
            throws SQLException {

        User owner = createOwner();

        rentalService.addRental(
                owner.id(),
                "Blue Estate",
                "A1",
                new BigDecimal("12000")
        );

        rentalService.addRental(
                owner.id(),
                "Blue Estate",
                "A2",
                new BigDecimal("14000")
        );

        var rentals = rentalService.getRentalsByOwner(
                owner.id()
        );

        assertEquals(2, rentals.size());
    }

    @Test
    void deleteRentalSuccessfully()
            throws SQLException {

        User owner = createOwner();

        var rental = rentalService.addRental(
                owner.id(),
                "Delete Estate",
                "D1",
                new BigDecimal("10000")
        );

        boolean deleted = rentalService.deleteRental(
                owner.id(),
                rental.id()
        );

        assertTrue(deleted);
    }

    @Test
    void cannotDeleteRentalOwnedByAnotherUser()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        var rental = rentalService.addRental(
                ownerA.id(),
                "Secure Estate",
                "E1",
                new BigDecimal("18000")
        );

        boolean deleted = rentalService.deleteRental(
                ownerB.id(),
                rental.id()
        );

        assertFalse(deleted);

        assertEquals(
                rental,
                rentalService.getRental(
                        ownerA.id(),
                        rental.id()
                )
        );
    }
}

