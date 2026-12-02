
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.UserRepository;
import tech.kood.rentaltracker.service.TenantService;

import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenantServiceTest {

    private final TenantService tenantService =
            new TenantService();

    private final UserRepository userRepository =
            new UserRepository();

    private User createOwner() throws SQLException {
        User owner = User.create(
                "tenant_service_owner_" + UUID.randomUUID(),
                UUID.randomUUID() + "@example.com"
        );

        userRepository.save(owner);
        return owner;
    }

    @Test
    void addTenantSuccessfully() throws SQLException {
        User owner = createOwner();

        var tenant = tenantService.addTenant(
                owner.id(),
                "John Kamau",
                "0712345678",
                "john@example.com"
        );

        assertNotNull(tenant);
        assertEquals(owner.id(), tenant.ownerId());
        assertEquals("John Kamau", tenant.fullName());
        assertEquals("0712345678", tenant.phoneNumber());
        assertEquals("john@example.com", tenant.email());
    }

    @Test
    void cannotAddTenantForNonexistentOwner() {
        UUID nonexistentOwner = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> tenantService.addTenant(
                        nonexistentOwner,
                        "Unknown Tenant",
                        "0700000000",
                        "unknown@example.com"
                )
        );
    }

    @Test
    void getTenantSuccessfully() throws SQLException {
        User owner = createOwner();

        var created = tenantService.addTenant(
                owner.id(),
                "Jane Wanjiku",
                "0722222222",
                "jane@example.com"
        );

        var retrieved = tenantService.getTenant(
                owner.id(),
                created.id()
        );

        assertEquals(created, retrieved);
    }

    @Test
    void cannotGetTenantOwnedByAnotherUser()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        var tenant = tenantService.addTenant(
                ownerA.id(),
                "Secure Tenant",
                "0733333333",
                "secure@example.com"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> tenantService.getTenant(
                        ownerB.id(),
                        tenant.id()
                )
        );
    }

    @Test
    void getTenantsByOwnerSuccessfully()
            throws SQLException {

        User owner = createOwner();

        tenantService.addTenant(
                owner.id(),
                "Tenant One",
                "0711111111",
                "one@example.com"
        );

        tenantService.addTenant(
                owner.id(),
                "Tenant Two",
                "0722222222",
                "two@example.com"
        );

        var tenants = tenantService.getTenantsByOwner(
                owner.id()
        );

        assertEquals(2, tenants.size());
    }

    @Test
    void deleteTenantSuccessfully()
            throws SQLException {

        User owner = createOwner();

        var tenant = tenantService.addTenant(
                owner.id(),
                "Delete Tenant",
                "0744444444",
                "delete@example.com"
        );

        boolean deleted = tenantService.deleteTenant(
                owner.id(),
                tenant.id()
        );

        assertTrue(deleted);
    }

    @Test
    void cannotDeleteTenantOwnedByAnotherUser()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        var tenant = tenantService.addTenant(
                ownerA.id(),
                "Protected Tenant",
                "0755555555",
                "protected@example.com"
        );

        boolean deleted = tenantService.deleteTenant(
                ownerB.id(),
                tenant.id()
        );

        assertFalse(deleted);

        assertEquals(
                tenant,
                tenantService.getTenant(
                        ownerA.id(),
                        tenant.id()
                )
        );
    }
}

