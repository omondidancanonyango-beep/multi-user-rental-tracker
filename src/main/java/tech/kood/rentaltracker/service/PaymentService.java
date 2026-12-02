
package tech.kood.rentaltracker.service;

import tech.kood.rentaltracker.model.Payment;
import tech.kood.rentaltracker.model.Tenancy;
import tech.kood.rentaltracker.repository.PaymentRepository;
import tech.kood.rentaltracker.repository.TenancyRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TenancyRepository tenancyRepository;
    private final UserRepository userRepository;

    public PaymentService() {
        this.paymentRepository = new PaymentRepository();
        this.tenancyRepository = new TenancyRepository();
        this.userRepository = new UserRepository();
    }

    public Payment recordPayment(
            UUID ownerId,
            UUID tenancyId,
            BigDecimal amount,
            LocalDate paymentDate,
            String paymentMethod,
            String reference
    ) throws SQLException {

        if (userRepository.findById(ownerId).isEmpty()) {
            throw new IllegalArgumentException("Owner does not exist.");
        }

        Tenancy tenancy = tenancyRepository
                .findById(ownerId, tenancyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenancy not found.")
                );

        if (paymentDate.isBefore(tenancy.startDate())) {
            throw new IllegalArgumentException(
                    "Payment date cannot be before the tenancy start date."
            );
        }

        if (tenancy.endDate() != null &&
                paymentDate.isAfter(tenancy.endDate())) {
            throw new IllegalArgumentException(
                    "Payment date cannot be after the tenancy end date."
            );
        }

        Payment payment = Payment.create(
                ownerId,
                tenancyId,
                amount,
                paymentDate,
                paymentMethod,
                reference
        );

        paymentRepository.save(payment);

        return payment;
    }

    public Payment getPayment(
            UUID ownerId,
            UUID paymentId
    ) throws SQLException {

        return paymentRepository.findById(ownerId, paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found.")
                );
    }

    public List<Payment> getPaymentsByOwner(
            UUID ownerId
    ) throws SQLException {

        return paymentRepository.findByOwnerId(ownerId);
    }

    public List<Payment> getPaymentsByTenancy(
            UUID ownerId,
            UUID tenancyId
    ) throws SQLException {

        tenancyRepository.findById(ownerId, tenancyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenancy not found.")
                );

        return paymentRepository.findByTenancyId(ownerId, tenancyId);
    }

    public boolean deletePayment(
            UUID ownerId,
            UUID paymentId
    ) throws SQLException {

        return paymentRepository.deleteById(ownerId, paymentId);
    }
}

