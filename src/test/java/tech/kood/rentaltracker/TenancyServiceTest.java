
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.RentalRepository;
import tech.kood.rentaltracker.repository.TenantRepository;
import tech.kood.rentaltracker.repository.UserRepository;
import tech.kood.rentaltracker.service.TenancyService;
import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.model.Tenant;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenancyServiceTest {

    private final TenancyService tenancyService =
            new TenancyService();

    private final UserRepository userRepository =
            new UserRepository();

    private final RentalRepository rentalRepository =
            new RentalRepository();

    private final TenantRepository tenantRepository =
            new TenantRepository();

    private User createOwner() throws SQLException {
        User owner = User.create(
                "tenancy_owner_" + UUID.randomUUID(),
                UUID.randomUUID() + "@example.com"
        );

        userRepository.save(owner);
        return owner;
    }

    private Rental createRental(User owner)
            throws SQLException {

        Rental rental = Rental.create(
                owner.id(),
                "Tenancy Test Apartments",
                "T-" + UUID.randomUUID(),
                new BigDecimal("15000")
        );

        rentalRepository.save(rental);
        return rental;
    }

    private Tenant createTenant(User owner)
            throws SQLException {

        Tenant tenant = Tenant.create(
                owner.id(),
                "Test Tenant",
                "0712345678",
                UUID.randomUUID() + "@example.com"
        );

        tenantRepository.save(tenant);
        return tenant;
    }

    @Test
    void createTenancySuccessfully()
            throws SQLException {

        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        var tenancy = tenancyService.createTenancy(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.now().minusDays(10),
                null,
                new BigDecimal("15000")
        );

        assertNotNull(tenancy);
        assertEquals(owner.id(), tenancy.ownerId());
        assertEquals(rental.id(), tenancy.rentalId());
        assertEquals(tenant.id(), tenancy.tenantId());
        assertEquals(
                new BigDecimal("15000"),
                tenancy.monthlyRent()
        );
    }

    @Test
    void cannotCreateTenancyForNonexistentOwner() {
        UUID nonexistentOwner = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> tenancyService.createTenancy(
                        nonexistentOwner,
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        LocalDate.now(),
                        null,
                        new BigDecimal("15000")
                )
        );
    }

    @Test
    void cannotConnectRentalFromAnotherOwner()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Rental rentalA = createRental(ownerA);
        Tenant tenantB = createTenant(ownerB);

        assertThrows(
                IllegalArgumentException.class,
                () -> tenancyService.createTenancy(
                        ownerB.id(),
                        rentalA.id(),
                        tenantB.id(),
                        LocalDate.now(),
                        null,
                        new BigDecimal("15000")
                )
        );
    }

    @Test
    void cannotConnectTenantFromAnotherOwner()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Rental rentalA = createRental(ownerA);
        Tenant tenantB = createTenant(ownerB);

        assertThrows(
                IllegalArgumentException.class,
                () -> tenancyService.createTenancy(
                        ownerA.id(),
                        rentalA.id(),
                        tenantB.id(),
                        LocalDate.now(),
                        null,
                        new BigDecimal("15000")
                )
        );
    }

    @Test
    void cannotCreateTenancyWithEndDateBeforeStartDate()
            throws SQLException {

        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        assertThrows(
                IllegalArgumentException.class,
                () -> tenancyService.createTenancy(
                        owner.id(),
                        rental.id(),
                        tenant.id(),
                        LocalDate.now(),
                        LocalDate.now().minusDays(1),
                        new BigDecimal("15000")
                )
        );
    }

    @Test
    void cannotCreateSecondActiveTenancyForRental()
            throws SQLException {

        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenantA = createTenant(owner);
        Tenant tenantB = createTenant(owner);

        tenancyService.createTenancy(
                owner.id(),
                rental.id(),
                tenantA.id(),
                LocalDate.now().minusDays(5),
                null,
                new BigDecimal("15000")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> tenancyService.createTenancy(
                        owner.id(),
                        rental.id(),
                        tenantB.id(),
                        LocalDate.now(),
                        null,
                        new BigDecimal("15000")
                )
        );
    }

    @Test
    void getTenancySuccessfully()
            throws SQLException {

        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        var created = tenancyService.createTenancy(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.now().minusDays(5),
                null,
                new BigDecimal("18000")
        );

        var retrieved = tenancyService.getTenancy(
                owner.id(),
                created.id()
        );

        assertEquals(created, retrieved);
    }

    @Test
    void cannotGetTenancyOwnedByAnotherUser()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Rental rentalA = createRental(ownerA);
        Tenant tenantA = createTenant(ownerA);

        var tenancy = tenancyService.createTenancy(
                ownerA.id(),
                rentalA.id(),
                tenantA.id(),
                LocalDate.now().minusDays(5),
                null,
                new BigDecimal("18000")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> tenancyService.getTenancy(
                        ownerB.id(),
                        tenancy.id()
                )
        );
    }

    @Test
    void getTenanciesByOwnerSuccessfully()
            throws SQLException {

        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        tenancyService.createTenancy(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.now().minusDays(5),
                null,
                new BigDecimal("18000")
        );

        var tenancies = tenancyService.getTenanciesByOwner(
                owner.id()
        );

        assertEquals(1, tenancies.size());
    }

    @Test
    void getTenanciesByRentalSuccessfully()
            throws SQLException {

        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        tenancyService.createTenancy(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.now().minusDays(5),
                null,
                new BigDecimal("18000")
        );

        var tenancies = tenancyService.getTenanciesByRental(
                owner.id(),
                rental.id()
        );

        assertEquals(1, tenancies.size());
    }

    @Test
    void deleteTenancySuccessfully()
            throws SQLException {

        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        var tenancy = tenancyService.createTenancy(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.now().minusDays(5),
                null,
                new BigDecimal("18000")
        );

        assertTrue(
                tenancyService.deleteTenancy(
                        owner.id(),
                        tenancy.id()
                )
        );
    }
}

