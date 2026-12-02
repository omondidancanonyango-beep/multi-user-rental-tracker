
package tech.kood.rentaltracker.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseManager {

    private static final String DEFAULT_DB_PATH =
            "./data/rental_tracker.db";

    private DatabaseManager() {
    }

    public static String getDatabasePath() {
        String configuredPath = System.getenv("RENTAL_DB_PATH");

        if (configuredPath == null || configuredPath.isBlank()) {
            return DEFAULT_DB_PATH;
        }

        return configuredPath;
    }

    public static Connection getConnection() throws SQLException {
        String databasePath = getDatabasePath();

        Path path = Path.of(databasePath).toAbsolutePath();
        Path parent = path.getParent();

        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new SQLException(
                        "Could not create database directory.", e
                );
            }
        }

        String url = "jdbc:sqlite:" + path;

        Connection connection = DriverManager.getConnection(url);

        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }

        return connection;
    }
}

