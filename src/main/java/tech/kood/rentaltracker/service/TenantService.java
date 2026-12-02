
package tech.kood.rentaltracker.service;

import tech.kood.rentaltracker.model.Tenant;
import tech.kood.rentaltracker.repository.TenantRepository;
import tech.kood.rentaltracker.repository.UserRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    public TenantService() {
        this.tenantRepository = new TenantRepository();
        this.userRepository = new UserRepository();
    }

    public Tenant addTenant(
            UUID ownerId,
            String fullName,
            String phoneNumber,
            String email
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

        Tenant tenant = Tenant.create(
                ownerId,
                fullName,
                phoneNumber,
                email
        );

        tenantRepository.save(tenant);

        return tenant;
    }

    public Tenant getTenant(
            UUID ownerId,
            UUID tenantId
    ) throws SQLException {

        return tenantRepository.findById(
                ownerId,
                tenantId
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Tenant not found for this owner."
                )
        );
    }

    public List<Tenant> getTenantsByOwner(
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

        return tenantRepository.findByOwnerId(ownerId);
    }

    public boolean deleteTenant(
            UUID ownerId,
            UUID tenantId
    ) throws SQLException {

        if (ownerId == null || tenantId == null) {
            throw new IllegalArgumentException(
                    "Owner ID and tenant ID are required."
            );
        }

        return tenantRepository.deleteById(
                ownerId,
                tenantId
        );
    }
}

