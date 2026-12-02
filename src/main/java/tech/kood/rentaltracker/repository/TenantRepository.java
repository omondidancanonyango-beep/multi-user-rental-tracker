
package tech.kood.rentaltracker.repository;

import tech.kood.rentaltracker.database.DatabaseManager;
import tech.kood.rentaltracker.model.Tenant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TenantRepository {

    public void save(Tenant tenant) throws SQLException {
        String sql = """
                INSERT INTO tenants (
                    id, owner_id, full_name,
                    phone_number, email
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, tenant.id().toString());
            statement.setString(2, tenant.ownerId().toString());
            statement.setString(3, tenant.fullName());
            statement.setString(4, tenant.phoneNumber());
            statement.setString(5, tenant.email());

            statement.executeUpdate();
        }
    }

    public Optional<Tenant> findById(
            UUID ownerId,
            UUID tenantId
    ) throws SQLException {

        String sql = """
                SELECT id, owner_id, full_name,
                       phone_number, email
                FROM tenants
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, tenantId.toString());
            statement.setString(2, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTenant(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Tenant> findByOwnerId(UUID ownerId)
            throws SQLException {

        String sql = """
                SELECT id, owner_id, full_name,
                       phone_number, email
                FROM tenants
                WHERE owner_id = ?
                ORDER BY full_name
                """;

        List<Tenant> tenants = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tenants.add(mapTenant(resultSet));
                }
            }
        }

        return tenants;
    }

    public List<Tenant> searchByName(
            UUID ownerId,
            String name
    ) throws SQLException {

        String sql = """
                SELECT id, owner_id, full_name,
                       phone_number, email
                FROM tenants
                WHERE owner_id = ?
                AND full_name LIKE ?
                ORDER BY full_name
                """;

        List<Tenant> tenants = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, ownerId.toString());
            statement.setString(2, "%" + name + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tenants.add(mapTenant(resultSet));
                }
            }
        }

        return tenants;
    }

    public boolean update(Tenant tenant) throws SQLException {
        String sql = """
                UPDATE tenants
                SET full_name = ?,
                    phone_number = ?,
                    email = ?
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, tenant.fullName());
            statement.setString(2, tenant.phoneNumber());
            statement.setString(3, tenant.email());
            statement.setString(4, tenant.id().toString());
            statement.setString(5, tenant.ownerId().toString());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(
            UUID ownerId,
            UUID tenantId
    ) throws SQLException {

        String sql = """
                DELETE FROM tenants
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, tenantId.toString());
            statement.setString(2, ownerId.toString());

            return statement.executeUpdate() > 0;
        }
    }

    private Tenant mapTenant(ResultSet resultSet)
            throws SQLException {

        return new Tenant(
                UUID.fromString(resultSet.getString("id")),
                UUID.fromString(resultSet.getString("owner_id")),
                resultSet.getString("full_name"),
                resultSet.getString("phone_number"),
                resultSet.getString("email")
        );
    }
}

