
package tech.kood.rentaltracker;

import tech.kood.rentaltracker.cli.MainMenu;
import tech.kood.rentaltracker.database.DatabaseInitializer;

import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        System.out.println("Multi-User Rental Tracker");
        System.out.println("=========================");

        try {
            DatabaseInitializer.initialize();

            System.out.println("Database initialized successfully.");
            System.out.println("Starting application...");

            MainMenu mainMenu = new MainMenu();
            mainMenu.start();

            System.out.println("Application closed.");

        } catch (SQLException e) {
            System.err.println("Database initialization failed.");
            e.printStackTrace();
        }
    }
}

