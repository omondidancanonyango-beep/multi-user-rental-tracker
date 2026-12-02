
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.Tenant;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.TenantRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenantRepositoryTest {

    private final TenantRepository tenantRepository =
            new TenantRepository();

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

    private Tenant createTenant(User owner) {
        return Tenant.create(
                owner.id(),
                "John Kamau",
                "0712345678",
                UUID.randomUUID() + "@example.com"
        );
    }

    @Test
    void saveAndFindTenantById() throws SQLException {
        User owner = createOwner();
        Tenant tenant = createTenant(owner);

        tenantRepository.save(tenant);

        var result = tenantRepository.findById(
                owner.id(),
                tenant.id()
        );

        assertTrue(result.isPresent());
        assertEquals(tenant, result.get());
    }

    @Test
    void findTenantsByOwnerId() throws SQLException {
        User owner = createOwner();

        Tenant firstTenant = Tenant.create(
                owner.id(),
                "John Kamau",
                "0711111111",
                UUID.randomUUID() + "@example.com"
        );

        Tenant secondTenant = Tenant.create(
                owner.id(),
                "Mary Wanjiku",
                "0722222222",
                UUID.randomUUID() + "@example.com"
        );

        tenantRepository.save(firstTenant);
        tenantRepository.save(secondTenant);

        var tenants = tenantRepository.findByOwnerId(owner.id());

        assertEquals(2, tenants.size());
        assertTrue(tenants.contains(firstTenant));
        assertTrue(tenants.contains(secondTenant));
    }

    @Test
    void searchTenantByName() throws SQLException {
        User owner = createOwner();

        Tenant firstTenant = Tenant.create(
                owner.id(),
                "John Kamau",
                "0711111111",
                UUID.randomUUID() + "@example.com"
        );

        Tenant secondTenant = Tenant.create(
                owner.id(),
                "John Mwangi",
                "0722222222",
                UUID.randomUUID() + "@example.com"
        );

        Tenant thirdTenant = Tenant.create(
                owner.id(),
                "Mary Wanjiku",
                "0733333333",
                UUID.randomUUID() + "@example.com"
        );

        tenantRepository.save(firstTenant);
        tenantRepository.save(secondTenant);
        tenantRepository.save(thirdTenant);

        var results = tenantRepository.searchByName(
                owner.id(),
                "John"
        );

        assertEquals(2, results.size());
        assertTrue(results.contains(firstTenant));
        assertTrue(results.contains(secondTenant));
        assertFalse(results.contains(thirdTenant));
    }

    @Test
    void ownerCannotRetrieveAnotherOwnersTenant()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenant tenant = createTenant(ownerA);

        tenantRepository.save(tenant);

        var result = tenantRepository.findById(
                ownerB.id(),
                tenant.id()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void updateTenantDetails() throws SQLException {
        User owner = createOwner();
        Tenant tenant = createTenant(owner);

        tenantRepository.save(tenant);

        Tenant updatedTenant = new Tenant(
                tenant.id(),
                tenant.ownerId(),
                "John Kamau Updated",
                "0799999999",
                "johnupdated@example.com"
        );

        boolean updated = tenantRepository.update(updatedTenant);

        assertTrue(updated);

        var result = tenantRepository.findById(
                owner.id(),
                tenant.id()
        );

        assertTrue(result.isPresent());
        assertEquals(updatedTenant, result.get());
    }

    @Test
    void ownerCannotUpdateAnotherOwnersTenant()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenant tenant = createTenant(ownerA);

        tenantRepository.save(tenant);

        Tenant attemptedUpdate = new Tenant(
                tenant.id(),
                ownerB.id(),
                "Unauthorized Update",
                "0700000000",
                "unauthorized@example.com"
        );

        boolean updated = tenantRepository.update(attemptedUpdate);

        assertFalse(updated);

        var original = tenantRepository.findById(
                ownerA.id(),
                tenant.id()
        );

        assertTrue(original.isPresent());
        assertEquals(tenant, original.get());
    }

    @Test
    void deleteTenantByOwnerId() throws SQLException {
        User owner = createOwner();
        Tenant tenant = createTenant(owner);

        tenantRepository.save(tenant);

        boolean deleted = tenantRepository.deleteById(
                owner.id(),
                tenant.id()
        );

        assertTrue(deleted);

        assertTrue(
                tenantRepository.findById(
                        owner.id(),
                        tenant.id()
                ).isEmpty()
        );
    }

    @Test
    void ownerCannotDeleteAnotherOwnersTenant()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenant tenant = createTenant(ownerA);

        tenantRepository.save(tenant);

        boolean deleted = tenantRepository.deleteById(
                ownerB.id(),
                tenant.id()
        );

        assertFalse(deleted);

        assertTrue(
                tenantRepository.findById(
                        ownerA.id(),
                        tenant.id()
                ).isPresent()
        );
    }
}



