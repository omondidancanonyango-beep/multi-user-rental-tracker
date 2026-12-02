
package tech.kood.rentaltracker.repository;

import tech.kood.rentaltracker.database.DatabaseManager;
import tech.kood.rentaltracker.model.Tenancy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TenancyRepository {

    public void save(Tenancy tenancy) throws SQLException {
        String sql = """
                INSERT INTO tenancies (
                    id, owner_id, rental_id, tenant_id,
                    start_date, end_date, monthly_rent
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, tenancy.id().toString());
            statement.setString(2, tenancy.ownerId().toString());
            statement.setString(3, tenancy.rentalId().toString());
            statement.setString(4, tenancy.tenantId().toString());
            statement.setString(5, tenancy.startDate().toString());

            if (tenancy.endDate() == null) {
                statement.setNull(6, java.sql.Types.VARCHAR);
            } else {
                statement.setString(6, tenancy.endDate().toString());
            }

            statement.setBigDecimal(7, tenancy.monthlyRent());

            statement.executeUpdate();
        }
    }

    public Optional<Tenancy> findById(
            UUID ownerId,
            UUID tenancyId
    ) throws SQLException {

        String sql = """
                SELECT id, owner_id, rental_id, tenant_id,
                       start_date, end_date, monthly_rent
                FROM tenancies
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, tenancyId.toString());
            statement.setString(2, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTenancy(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Tenancy> findByOwnerId(UUID ownerId)
            throws SQLException {

        String sql = """
                SELECT id, owner_id, rental_id, tenant_id,
                       start_date, end_date, monthly_rent
                FROM tenancies
                WHERE owner_id = ?
                ORDER BY start_date DESC
                """;

        List<Tenancy> tenancies = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tenancies.add(mapTenancy(resultSet));
                }
            }
        }

        return tenancies;
    }

    public List<Tenancy> findByRentalId(
            UUID ownerId,
            UUID rentalId
    ) throws SQLException {

        String sql = """
                SELECT id, owner_id, rental_id, tenant_id,
                       start_date, end_date, monthly_rent
                FROM tenancies
                WHERE owner_id = ? AND rental_id = ?
                ORDER BY start_date DESC
                """;

        List<Tenancy> tenancies = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, ownerId.toString());
            statement.setString(2, rentalId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tenancies.add(mapTenancy(resultSet));
                }
            }
        }

        return tenancies;
    }

    public boolean update(Tenancy tenancy) throws SQLException {
        String sql = """
                UPDATE tenancies
                SET end_date = ?, monthly_rent = ?
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            if (tenancy.endDate() == null) {
                statement.setNull(1, java.sql.Types.VARCHAR);
            } else {
                statement.setString(1, tenancy.endDate().toString());
            }

            statement.setBigDecimal(2, tenancy.monthlyRent());
            statement.setString(3, tenancy.id().toString());
            statement.setString(4, tenancy.ownerId().toString());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(
            UUID ownerId,
            UUID tenancyId
    ) throws SQLException {

        String sql = """
                DELETE FROM tenancies
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, tenancyId.toString());
            statement.setString(2, ownerId.toString());

            return statement.executeUpdate() > 0;
        }
    }

    private Tenancy mapTenancy(ResultSet resultSet)
            throws SQLException {

        String endDate = resultSet.getString("end_date");

        return new Tenancy(
                UUID.fromString(resultSet.getString("id")),
                UUID.fromString(resultSet.getString("owner_id")),
                UUID.fromString(resultSet.getString("rental_id")),
                UUID.fromString(resultSet.getString("tenant_id")),
                LocalDate.parse(resultSet.getString("start_date")),
                endDate == null ? null : LocalDate.parse(endDate),
                resultSet.getBigDecimal("monthly_rent")
        );
    }
}

