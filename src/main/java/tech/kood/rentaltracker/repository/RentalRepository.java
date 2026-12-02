
package tech.kood.rentaltracker.repository;

import tech.kood.rentaltracker.database.DatabaseManager;
import tech.kood.rentaltracker.model.Rental;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RentalRepository {

    public void save(Rental rental) throws SQLException {
        String sql = """
                INSERT INTO rentals (
                    id, owner_id, property_name,
                    unit_number, monthly_rent
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, rental.id().toString());
            statement.setString(2, rental.ownerId().toString());
            statement.setString(3, rental.propertyName());
            statement.setString(4, rental.unitNumber());
            statement.setBigDecimal(5, rental.monthlyRent());

            statement.executeUpdate();
        }
    }

    public Optional<Rental> findById(
            UUID ownerId,
            UUID rentalId
    ) throws SQLException {

        String sql = """
                SELECT id, owner_id, property_name,
                       unit_number, monthly_rent
                FROM rentals
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, rentalId.toString());
            statement.setString(2, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRental(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Rental> findByOwnerId(UUID ownerId)
            throws SQLException {

        String sql = """
                SELECT id, owner_id, property_name,
                       unit_number, monthly_rent
                FROM rentals
                WHERE owner_id = ?
                ORDER BY property_name, unit_number
                """;

        List<Rental> rentals = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rentals.add(mapRental(resultSet));
                }
            }
        }

        return rentals;
    }

    public boolean deleteById(
            UUID ownerId,
            UUID rentalId
    ) throws SQLException {

        String sql = """
                DELETE FROM rentals
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, rentalId.toString());
            statement.setString(2, ownerId.toString());

            return statement.executeUpdate() > 0;
        }
    }

    private Rental mapRental(ResultSet resultSet)
            throws SQLException {

        return new Rental(
                UUID.fromString(resultSet.getString("id")),
                UUID.fromString(resultSet.getString("owner_id")),
                resultSet.getString("property_name"),
                resultSet.getString("unit_number"),
                resultSet.getBigDecimal("monthly_rent")
        );
    }
}

