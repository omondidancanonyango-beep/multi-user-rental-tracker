
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.Payment;
import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.model.Tenant;
import tech.kood.rentaltracker.model.Tenancy;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.PaymentRepository;
import tech.kood.rentaltracker.repository.RentalRepository;
import tech.kood.rentaltracker.repository.TenantRepository;
import tech.kood.rentaltracker.repository.TenancyRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentRepositoryTest {

    private final UserRepository userRepository =
            new UserRepository();

    private final RentalRepository rentalRepository =
            new RentalRepository();

    private final TenantRepository tenantRepository =
            new TenantRepository();

    private final TenancyRepository tenancyRepository =
            new TenancyRepository();

    private final PaymentRepository paymentRepository =
            new PaymentRepository();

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
                "UNIT_" + UUID.randomUUID(),
                new BigDecimal("15000")
        );

        rentalRepository.save(rental);

        Tenant tenant = Tenant.create(
                owner.id(),
                "Payment Test Tenant",
                "+254700123456",
                UUID.randomUUID() + "@example.com"
        );

        tenantRepository.save(tenant);

        Tenancy tenancy = Tenancy.create(
                owner.id(),
                rental.id(),
                tenant.id(),
                LocalDate.of(2026, 12, 1),
                new BigDecimal("15000")
        );

        tenancyRepository.save(tenancy);

        return tenancy;
    }

    private Payment createPayment(
            User owner,
            Tenancy tenancy
    ) {

        return Payment.create(
                owner.id(),
                tenancy.id(),
                new BigDecimal("15000"),
                LocalDate.of(2026, 12, 1),
                "M-Pesa",
                "REF_" + UUID.randomUUID()
        );
    }

    @Test
    void saveAndFindPaymentById() throws SQLException {
        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);
        Payment payment = createPayment(owner, tenancy);

        paymentRepository.save(payment);

        var result = paymentRepository.findById(
                owner.id(),
                payment.id()
        );

        assertTrue(result.isPresent());
        assertEquals(payment, result.get());
    }

    @Test
    void findPaymentsByOwnerId() throws SQLException {
        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        Payment payment1 = createPayment(owner, tenancy);
        Payment payment2 = createPayment(owner, tenancy);

        paymentRepository.save(payment1);
        paymentRepository.save(payment2);

        var payments = paymentRepository.findByOwnerId(
                owner.id()
        );

        assertEquals(2, payments.size());
        assertTrue(payments.contains(payment1));
        assertTrue(payments.contains(payment2));
    }

    @Test
    void findPaymentsByTenancyId() throws SQLException {
        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);

        Payment payment1 = createPayment(owner, tenancy);
        Payment payment2 = createPayment(owner, tenancy);

        paymentRepository.save(payment1);
        paymentRepository.save(payment2);

        var payments = paymentRepository.findByTenancyId(
                owner.id(),
                tenancy.id()
        );

        assertEquals(2, payments.size());
        assertTrue(payments.contains(payment1));
        assertTrue(payments.contains(payment2));
    }

    @Test
    void ownerCannotRetrieveAnotherOwnersPayment()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenancy tenancy = createTenancy(ownerA);
        Payment payment = createPayment(ownerA, tenancy);

        paymentRepository.save(payment);

        var result = paymentRepository.findById(
                ownerB.id(),
                payment.id()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void deletePaymentByOwnerId() throws SQLException {
        User owner = createOwner();
        Tenancy tenancy = createTenancy(owner);
        Payment payment = createPayment(owner, tenancy);

        paymentRepository.save(payment);

        boolean deleted = paymentRepository.deleteById(
                owner.id(),
                payment.id()
        );

        assertTrue(deleted);

        assertTrue(
                paymentRepository.findById(
                        owner.id(),
                        payment.id()
                ).isEmpty()
        );
    }

    @Test
    void ownerCannotDeleteAnotherOwnersPayment()
            throws SQLException {

        User ownerA = createOwner();
        User ownerB = createOwner();

        Tenancy tenancy = createTenancy(ownerA);
        Payment payment = createPayment(ownerA, tenancy);

        paymentRepository.save(payment);

        boolean deleted = paymentRepository.deleteById(
                ownerB.id(),
                payment.id()
        );

        assertFalse(deleted);

        assertTrue(
                paymentRepository.findById(
                        ownerA.id(),
                        payment.id()
                ).isPresent()
        );
    }
}
