
package tech.kood.rentaltracker.repository;

import tech.kood.rentaltracker.database.DatabaseManager;
import tech.kood.rentaltracker.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PaymentRepository {

    public void save(Payment payment) throws SQLException {
        String sql = """
                INSERT INTO payments (
                    id, owner_id, tenancy_id, amount,
                    payment_date, payment_method, reference
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, payment.id().toString());
            statement.setString(2, payment.ownerId().toString());
            statement.setString(3, payment.tenancyId().toString());
            statement.setBigDecimal(4, payment.amount());
            statement.setString(5, payment.paymentDate().toString());
            statement.setString(6, payment.paymentMethod());
            statement.setString(7, payment.reference());

            statement.executeUpdate();
        }
    }

    public Optional<Payment> findById(
            UUID ownerId,
            UUID paymentId
    ) throws SQLException {

        String sql = """
                SELECT id, owner_id, tenancy_id, amount,
                       payment_date, payment_method, reference
                FROM payments
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, paymentId.toString());
            statement.setString(2, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapPayment(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Payment> findByOwnerId(UUID ownerId)
            throws SQLException {

        String sql = """
                SELECT id, owner_id, tenancy_id, amount,
                       payment_date, payment_method, reference
                FROM payments
                WHERE owner_id = ?
                ORDER BY payment_date DESC
                """;

        List<Payment> payments = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, ownerId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    payments.add(mapPayment(resultSet));
                }
            }
        }

        return payments;
    }

    public List<Payment> findByTenancyId(
            UUID ownerId,
            UUID tenancyId
    ) throws SQLException {

        String sql = """
                SELECT id, owner_id, tenancy_id, amount,
                       payment_date, payment_method, reference
                FROM payments
                WHERE owner_id = ? AND tenancy_id = ?
                ORDER BY payment_date DESC
                """;

        List<Payment> payments = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, ownerId.toString());
            statement.setString(2, tenancyId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    payments.add(mapPayment(resultSet));
                }
            }
        }

        return payments;
    }

    public boolean deleteById(
            UUID ownerId,
            UUID paymentId
    ) throws SQLException {

        String sql = """
                DELETE FROM payments
                WHERE id = ? AND owner_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, paymentId.toString());
            statement.setString(2, ownerId.toString());

            return statement.executeUpdate() > 0;
        }
    }

    private Payment mapPayment(ResultSet resultSet)
            throws SQLException {

        return new Payment(
                UUID.fromString(resultSet.getString("id")),
                UUID.fromString(resultSet.getString("owner_id")),
                UUID.fromString(resultSet.getString("tenancy_id")),
                resultSet.getBigDecimal("amount"),
                LocalDate.parse(resultSet.getString("payment_date")),
                resultSet.getString("payment_method"),
                resultSet.getString("reference")
        );
    }
}
