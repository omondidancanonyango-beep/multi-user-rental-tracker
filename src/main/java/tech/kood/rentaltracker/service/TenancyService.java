
package tech.kood.rentaltracker.service;

import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.model.Tenant;
import tech.kood.rentaltracker.model.Tenancy;
import tech.kood.rentaltracker.repository.RentalRepository;
import tech.kood.rentaltracker.repository.TenantRepository;
import tech.kood.rentaltracker.repository.TenancyRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class TenancyService {

    private final TenancyRepository tenancyRepository;
    private final RentalRepository rentalRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    public TenancyService() {
        this.tenancyRepository = new TenancyRepository();
        this.rentalRepository = new RentalRepository();
        this.tenantRepository = new TenantRepository();
        this.userRepository = new UserRepository();
    }

    public Tenancy createTenancy(
            UUID ownerId,
            UUID rentalId,
            UUID tenantId,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal monthlyRent
    ) throws SQLException {

        if (ownerId == null
                || rentalId == null
                || tenantId == null
                || startDate == null
                || monthlyRent == null) {

            throw new IllegalArgumentException(
                    "Owner, rental, tenant, start date and rent are required."
            );
        }

        if (userRepository.findById(ownerId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Owner does not exist."
            );
        }

        Rental rental = rentalRepository.findById(
                ownerId,
                rentalId
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Rental does not belong to this owner or does not exist."
                )
        );

        Tenant tenant = tenantRepository.findById(
                ownerId,
                tenantId
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Tenant does not belong to this owner or does not exist."
                )
        );

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Tenancy end date cannot be before its start date."
            );
        }

        List<Tenancy> existingTenancies =
                tenancyRepository.findByRentalId(
                        ownerId,
                        rental.id()
                );

        for (Tenancy existing : existingTenancies) {
            if (existing.isActive()) {
                throw new IllegalArgumentException(
                        "This rental already has an active tenancy."
                );
            }
        }

        Tenancy tenancy = Tenancy.create(
                ownerId,
                rentalId,
                tenantId,
                startDate,
                monthlyRent
        );

        if (endDate != null) {
            tenancy = tenancy.end(endDate);
        }

        tenancyRepository.save(tenancy);

        return tenancy;
    }

    public Tenancy getTenancy(
            UUID ownerId,
            UUID tenancyId
    ) throws SQLException {

        return tenancyRepository.findById(
                ownerId,
                tenancyId
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Tenancy not found for this owner."
                )
        );
    }

    public List<Tenancy> getTenanciesByOwner(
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

        return tenancyRepository.findByOwnerId(ownerId);
    }

    public List<Tenancy> getTenanciesByRental(
            UUID ownerId,
            UUID rentalId
    ) throws SQLException {

        if (ownerId == null || rentalId == null) {
            throw new IllegalArgumentException(
                    "Owner ID and rental ID are required."
            );
        }

        rentalRepository.findById(
                ownerId,
                rentalId
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Rental not found for this owner."
                )
        );

        return tenancyRepository.findByRentalId(
                ownerId,
                rentalId
        );
    }

    public boolean deleteTenancy(
            UUID ownerId,
            UUID tenancyId
    ) throws SQLException {

        if (ownerId == null || tenancyId == null) {
            throw new IllegalArgumentException(
                    "Owner ID and tenancy ID are required."
            );
        }

        return tenancyRepository.deleteById(
                ownerId,
                tenancyId
        );
    }
}

