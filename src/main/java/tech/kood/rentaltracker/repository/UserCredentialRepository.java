
package tech.kood.rentaltracker.repository;

import tech.kood.rentaltracker.database.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class UserCredentialRepository {

    public void save(UUID userId, String passwordHash)
            throws SQLException {

        String sql = """
                INSERT INTO user_credentials (user_id, password_hash)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId.toString());
            statement.setString(2, passwordHash);

            statement.executeUpdate();
        }
    }

    public Optional<String> findPasswordHashByUserId(UUID userId)
            throws SQLException {

        String sql = """
                SELECT password_hash
                FROM user_credentials
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(
                            resultSet.getString("password_hash")
                    );
                }
            }
        }

        return Optional.empty();
    }

    public boolean updatePassword(UUID userId, String newPasswordHash)
            throws SQLException {

        String sql = """
                UPDATE user_credentials
                SET password_hash = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, newPasswordHash);
            statement.setString(2, userId.toString());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteByUserId(UUID userId) throws SQLException {

        String sql = """
                DELETE FROM user_credentials
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId.toString());

            return statement.executeUpdate() > 0;
        }
    }
}

