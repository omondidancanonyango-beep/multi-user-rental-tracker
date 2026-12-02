
package tech.kood.rentaltracker;

import tech.kood.rentaltracker.cli.MainMenu;
import tech.kood.rentaltracker.database.DatabaseInitializer;
import tech.kood.rentaltracker.logging.FileLogger;

import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        System.out.println("Multi-User Rental Tracker");
        System.out.println("=========================");

        FileLogger.info("Application starting.");

        try {
            DatabaseInitializer.initialize();

            System.out.println("Database initialized successfully.");
            System.out.println("Starting application...");

            FileLogger.info("Database initialized successfully.");

            MainMenu mainMenu = new MainMenu();
            mainMenu.start();

            System.out.println("Application closed.");
            FileLogger.info("Application closed normally.");

        } catch (SQLException e) {
            System.err.println("Database initialization failed.");
            e.printStackTrace();

            FileLogger.error("Database initialization failed.", e);
        }
    }
}

