
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.database.DatabaseInitializer;
import tech.kood.rentaltracker.database.DatabaseManager;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseInitializerTest {

    @Test
    void initializeCreatesRequiredTables() throws SQLException {
        DatabaseInitializer.initialize();

        String[] tables = {
                "users",
                "rentals",
                "tenants",
                "tenancies",
                "payments"
        };

        try (Connection connection = DatabaseManager.getConnection()) {
            for (String table : tables) {
                try (var statement = connection.prepareStatement("""
                        SELECT COUNT(*)
                        FROM sqlite_master
                        WHERE type = 'table'
                        AND name = ?
                        """)) {

                    statement.setString(1, table);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        resultSet.next();
                        assertEquals(
                                1,
                                resultSet.getInt(1),
                                "Table should exist: " + table
                        );
                    }
                }
            }
        }
    }
}
