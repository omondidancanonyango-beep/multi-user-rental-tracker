
package tech.kood.rentaltracker;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionConfigurationException;
import tech.kood.rentaltracker.database.DatabaseInitializer;

import java.sql.SQLException;

public class DatabaseTestExtension implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) {
        try {
            DatabaseInitializer.initialize();
        } catch (SQLException e) {
            throw new ExtensionConfigurationException(
                    "Could not initialize the test database.", e
            );
        }
    }
}

