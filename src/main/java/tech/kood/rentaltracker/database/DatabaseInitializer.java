
package tech.kood.rentaltracker.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id TEXT PRIMARY KEY,
                        username TEXT NOT NULL UNIQUE,
                        email TEXT NOT NULL UNIQUE,
                        created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS user_credentials (
                        user_id TEXT PRIMARY KEY,
                        password_hash TEXT NOT NULL,
                        created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        FOREIGN KEY (user_id)
                            REFERENCES users(id)
                            ON DELETE CASCADE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS rentals (
                        id TEXT PRIMARY KEY,
                        owner_id TEXT NOT NULL,
                        property_name TEXT NOT NULL,
                        unit_number TEXT NOT NULL,
                        monthly_rent NUMERIC NOT NULL
                            CHECK (monthly_rent > 0),

                        UNIQUE (id, owner_id),
                        UNIQUE (owner_id, property_name, unit_number),

                        FOREIGN KEY (owner_id)
                            REFERENCES users(id)
                            ON DELETE CASCADE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS tenants (
                        id TEXT PRIMARY KEY,
                        owner_id TEXT NOT NULL,
                        full_name TEXT NOT NULL,
                        phone_number TEXT NOT NULL,
                        email TEXT NOT NULL,

                        UNIQUE (id, owner_id),

                        FOREIGN KEY (owner_id)
                            REFERENCES users(id)
                            ON DELETE CASCADE
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS tenancies (
                        id TEXT PRIMARY KEY,
                        owner_id TEXT NOT NULL,
                        rental_id TEXT NOT NULL,
                        tenant_id TEXT NOT NULL,
                        start_date TEXT NOT NULL,
                        end_date TEXT,
                        monthly_rent NUMERIC NOT NULL
                            CHECK (monthly_rent > 0),

                        CHECK (
                            end_date IS NULL
                            OR end_date >= start_date
                        ),

                        UNIQUE (id, owner_id),

                        FOREIGN KEY (owner_id)
                            REFERENCES users(id)
                            ON DELETE CASCADE,

                        FOREIGN KEY (rental_id, owner_id)
                            REFERENCES rentals(id, owner_id),

                        FOREIGN KEY (tenant_id, owner_id)
                            REFERENCES tenants(id, owner_id)
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS payments (
                        id TEXT PRIMARY KEY,
                        owner_id TEXT NOT NULL,
                        tenancy_id TEXT NOT NULL,
                        amount NUMERIC NOT NULL
                            CHECK (amount > 0),
                        payment_date TEXT NOT NULL,
                        payment_method TEXT NOT NULL,
                        reference TEXT,

                        FOREIGN KEY (tenancy_id, owner_id)
                            REFERENCES tenancies(id, owner_id)
                            ON DELETE CASCADE
                    )
                    """);

            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_rentals_owner
                    ON rentals(owner_id)
                    """);

            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_tenants_owner
                    ON tenants(owner_id)
                    """);

            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_tenancies_owner
                    ON tenancies(owner_id)
                    """);

            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_payments_owner
                    ON payments(owner_id)
                    """);

            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_payments_tenancy
                    ON payments(tenancy_id)
                    """);
        }
    }
}

