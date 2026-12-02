
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.model.Tenant;
import tech.kood.rentaltracker.model.Tenancy;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.RentalRepository;
import tech.kood.rentaltracker.repository.TenancyRepository;
import tech.kood.rentaltracker.repository.TenantRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenancyRepositoryTest {

    private final UserRepository userRepository =
            new UserRepository();

    private final RentalRepository rentalRepository =
            new RentalRepository();

    private final TenantRepository tenantRepository =
            new TenantRepository();

    private final TenancyRepository tenancyRepository =
            new TenancyRepository();

    private User createOwner() throws SQLException {
        User owner = User.create(
                "tenancy_owner_" + UUID.randomUUID(),
                UUID.randomUUID() + "@example.com"
        );

        userRepository.save(owner);
        return owner;
    }

    private Rental createRental(User owner) throws SQLException {
        Rental rental = Rental.create(
                owner.id(),
                "Test Apartments",
                "UNIT_" + UUID.randomUUID(),
                new BigDecimal("15000")
        );

        rentalRepository.save(rental);
        return rental;
    }

    private Tenant createTenant(User owner) throws SQLException {
        Tenant tenant = Tenant.create(
                owner.id(),
                "Test Tenant",
                "+254700123456",
                UUID.randomUUID() + "@example.com"
        );

        tenantRepository.save(tenant);
        return tenant;
    }

    private Tenancy createTenancy(
            User owner,
            Rental rental,
            Tenant tenant
    ) {
        return Tenancy.create(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.of(2026, 12, 1),
                new BigDecimal("15000")
        );
    }

    @Test
    void saveAndFindTenancyById() throws SQLException {
        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        Tenancy tenancy = createTenancy(
                owner, rental, tenant
        );

        tenancyRepository.save(tenancy);

        var result = tenancyRepository.findById(
                owner.id(),
                tenancy.id()
        );

        assertTrue(result.isPresent());
        assertEquals(tenancy, result.get());
    }

    @Test
    void findTenanciesByOwnerId() throws SQLException {
        User owner = createOwner();

        Rental rental1 = createRental(owner);
        Tenant tenant1 = createTenant(owner);

        Rental rental2 = createRental(owner);
        Tenant tenant2 = createTenant(owner);

        Tenancy tenancy1 = createTenancy(
                owner, rental1, tenant1
        );

        Tenancy tenancy2 = createTenancy(
                owner, rental2, tenant2
        );

        tenancyRepository.save(tenancy1);
        tenancyRepository.save(tenancy2);

        var tenancies = tenancyRepository.findByOwnerId(
                owner.id()
        );

        assertEquals(2, tenancies.size());
        assertTrue(tenancies.contains(tenancy1));
        assertTrue(tenancies.contains(tenancy2));
    }

    @Test
    void findTenanciesByRentalId() throws SQLException {
        User owner = createOwner();
        Rental rental = createRental(owner);

        Tenant tenant1 = createTenant(owner);
        Tenant tenant2 = createTenant(owner);

        Tenancy tenancy1 = createTenancy(
                owner, rental, tenant1
        );

        Tenancy tenancy2 = createTenancy(
                owner, rental, tenant2
        );

        tenancyRepository.save(tenancy1);
        tenancyRepository.save(tenancy2);

        var tenancies = tenancyRepository.findByRentalId(
                owner.id(),
                rental.id()
        );

        assertEquals(2, tenancies.size());
        assertTrue(tenancies.contains(tenancy1));
        assertTrue(tenancies.contains(tenancy2));
    }

    @Test
    void ownerCannotRetrieveAnotherOwnersTenancy()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Rental rental = createRental(ownerA);
        Tenant tenant = createTenant(ownerA);

        Tenancy tenancy = createTenancy(
                ownerA, rental, tenant
        );

        tenancyRepository.save(tenancy);

        var result = tenancyRepository.findById(
                ownerB.id(),
                tenancy.id()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void updateTenancyEndDateAndRent() throws SQLException {
        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        Tenancy tenancy = createTenancy(
                owner, rental, tenant
        );

        tenancyRepository.save(tenancy);

        Tenancy updatedTenancy = tenancy.end(
                LocalDate.of(2027, 11, 30)
        );

        boolean updated = tenancyRepository.update(
                updatedTenancy
        );

        assertTrue(updated);

        var result = tenancyRepository.findById(
                owner.id(),
                tenancy.id()
        );

        assertTrue(result.isPresent());
        assertEquals(
                LocalDate.of(2027, 11, 30),
                result.get().endDate()
        );
    }

    @Test
    void deleteTenancyByOwnerId() throws SQLException {
        User owner = createOwner();
        Rental rental = createRental(owner);
        Tenant tenant = createTenant(owner);

        Tenancy tenancy = createTenancy(
                owner, rental, tenant
        );

        tenancyRepository.save(tenancy);

        boolean deleted = tenancyRepository.deleteById(
                owner.id(),
                tenancy.id()
        );

        assertTrue(deleted);

        assertTrue(
                tenancyRepository.findById(
                        owner.id(),
                        tenancy.id()
                ).isEmpty()
        );
    }

    @Test
    void ownerCannotDeleteAnotherOwnersTenancy()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Rental rental = createRental(ownerA);
        Tenant tenant = createTenant(ownerA);

        Tenancy tenancy = createTenancy(
                ownerA, rental, tenant
        );

        tenancyRepository.save(tenancy);

        boolean deleted = tenancyRepository.deleteById(
                ownerB.id(),
                tenancy.id()
        );

        assertFalse(deleted);

        assertTrue(
                tenancyRepository.findById(
                        ownerA.id(),
                        tenancy.id()
                ).isPresent()
        );
    }
}