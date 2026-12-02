
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.Payment;
import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.model.Tenant;
import tech.kood.rentaltracker.model.Tenancy;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.RentalRepository;
import tech.kood.rentaltracker.repository.TenantRepository;
import tech.kood.rentaltracker.repository.TenancyRepository;
import tech.kood.rentaltracker.repository.UserRepository;
import tech.kood.rentaltracker.service.PaymentService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    private final PaymentService paymentService =
            new PaymentService();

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
                "payment_owner_" + UUID.randomUUID(),
                UUID.randomUUID() + "@example.com"
        );

        userRepository.save(owner);
        return owner;
    }

    private Tenancy createTenancy(User owner)
            throws SQLException {

        Rental rental = Rental.create(
                owner.id(),
                "Payment Test Apartments",
                "P-" + UUID.randomUUID(),
                new BigDecimal("15000")
        );

        rentalRepository.save(rental);

        Tenant tenant = Tenant.create(
                owner.id(),
                "Payment Test Tenant",
                "0712345678",
                UUID.randomUUID() + "@example.com"
        );

        tenantRepository.save(tenant);

        Tenancy tenancy = Tenancy.create(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.now().minusDays(10),
                new BigDecimal("15000")
        );

        tenancyRepository.save(tenancy);

        return tenancy;
    }

    @Test
    void recordPaymentSuccessfully() throws SQLException {
        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        Payment payment = paymentService.recordPayment(
                owner.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.now(),
                "M-Pesa",
                "QWE123ABC"
        );

        assertNotNull(payment);
        assertEquals(owner.id(), payment.ownerId());
        assertEquals(tenancy.id(), payment.tenancyId());
        assertEquals(
                new BigDecimal("15000"),
                payment.amount()
        );
        assertEquals("M-Pesa", payment.paymentMethod());
    }

    @Test
    void cannotRecordPaymentForNonexistentOwner() {
        UUID nonexistentOwner = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.recordPayment(
                        nonexistentOwner,
                        UUID.randomUUID(),
                        new BigDecimal("15000"),
                        LocalDate.now(),
                        "Cash",
                        "REF001"
                )
        );
    }

    @Test
    void cannotRecordPaymentForAnotherOwnersTenancy()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenancy tenancyA = createTenancy(ownerA);

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.recordPayment(
                        ownerB.id(),
                        tenancyA.id(),
                        new BigDecimal("15000"),
                        LocalDate.now(),
                        "Cash",
                        "REF002"
                )
        );
    }

    @Test
    void cannotRecordPaymentBeforeTenancyStarts()
            throws SQLException {

        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.recordPayment(
                        owner.id(),
                        tenancy.id(),
                        new BigDecimal("15000"),
                        tenancy.startDate().minusDays(1),
                        "Cash",
                        "REF003"
                )
        );
    }

    @Test
    void getPaymentSuccessfully() throws SQLException {
        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        Payment created = paymentService.recordPayment(
                owner.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.now(),
                "M-Pesa",
                "REF004"
        );

        Payment retrieved = paymentService.getPayment(
                owner.id(),
                created.id()
        );

        assertEquals(created, retrieved);
    }

    @Test
    void cannotGetPaymentOwnedByAnotherUser()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenancy tenancy = createTenancy(ownerA);

        Payment payment = paymentService.recordPayment(
                ownerA.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.now(),
                "Cash",
                "REF005"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.getPayment(
                        ownerB.id(),
                        payment.id()
                )
        );
    }

    @Test
    void getPaymentsByOwnerSuccessfully()
            throws SQLException {

        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        paymentService.recordPayment(
                owner.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.now(),
                "M-Pesa",
                "REF006"
        );

        var payments = paymentService.getPaymentsByOwner(
                owner.id()
        );

        assertEquals(1, payments.size());
    }

    @Test
    void getPaymentsByTenancySuccessfully()
            throws SQLException {

        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        paymentService.recordPayment(
                owner.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.now(),
                "Cash",
                "REF007"
        );

        var payments = paymentService.getPaymentsByTenancy(
                owner.id(),
                tenancy.id()
        );

        assertEquals(1, payments.size());
    }

    @Test
    void deletePaymentSuccessfully()
            throws SQLException {

        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        Payment payment = paymentService.recordPayment(
                owner.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.now(),
                "Cash",
                "REF008"
        );

        assertTrue(
                paymentService.deletePayment(
                        owner.id(),
                        payment.id()
                )
        );
    }

    @Test
    void cannotDeletePaymentOwnedByAnotherUser()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenancy tenancy = createTenancy(ownerA);

        Payment payment = paymentService.recordPayment(
                ownerA.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.now(),
                "Cash",
                "REF009"
        );

        assertFalse(
                paymentService.deletePayment(
                        ownerB.id(),
                        payment.id()
                )
        );

        assertEquals(
                payment,
                paymentService.getPayment(
                        ownerA.id(),
                        payment.id()
                )
        );
    }
}
