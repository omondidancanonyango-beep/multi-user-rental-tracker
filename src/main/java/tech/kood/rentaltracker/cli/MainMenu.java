
package tech.kood.rentaltracker.cli;

import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.service.AuthenticationService;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;
import java.util.Scanner;

public class MainMenu {

    private final Scanner scanner;
    private final AuthenticationService authenticationService;

    public MainMenu() {
        this.scanner = new Scanner(System.in);
        this.authenticationService = new AuthenticationService();
    }

    public void start() {
        boolean running = true;

        while (running) {
            displayMenu();

            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> registerUser();
                case "2" -> loginUser();
                case "3" -> displayInformation();
                case "0" -> {
                    System.out.println(
                            "Thank you for using Rental Tracker. Goodbye!"
                    );
                    running = false;
                }
                default -> System.out.println(
                        "Invalid choice. Please try again."
                );
            }
        }
    }

    private void registerUser() {
        System.out.println("\n========== USER REGISTRATION ==========");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter password (minimum 8 characters): ");
        char[] password = scanner.nextLine().toCharArray();

        System.out.print("Confirm password: ");
        char[] confirmation = scanner.nextLine().toCharArray();

        try {
            if (!Arrays.equals(password, confirmation)) {
                System.out.println("Passwords do not match.");
                return;
            }

            User user = authenticationService.register(
                    username,
                    email,
                    password
            );

            System.out.println("\nRegistration successful!");
            System.out.println("Welcome, " + user.username() + ".");
            System.out.println("You can now log in.");

        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "Registration failed: " + exception.getMessage()
            );

        } catch (SQLException exception) {
            System.out.println(
                    "Database error during registration: "
                            + exception.getMessage()
            );

        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }

    private void loginUser() {
        System.out.println("\n========== USER LOGIN ==========");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        char[] password = scanner.nextLine().toCharArray();

        try {
            Optional<User> result = authenticationService.login(
                    username,
                    password
            );

            if (result.isPresent()) {
                User user = result.get();

                System.out.println("\nLogin successful!");
                System.out.println("Welcome back, " + user.username() + "!");

                DashboardMenu dashboard = new DashboardMenu(
                        scanner,
                        user
                );

                dashboard.start();

            } else {
                System.out.println(
                        "Login failed. Invalid username or password."
                );
            }

        } catch (SQLException exception) {
            System.out.println(
                    "Database error during login: "
                            + exception.getMessage()
            );

        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void displayInformation() {
        System.out.println("\n========== APPLICATION INFORMATION ==========");
        System.out.println("Multi-User Rental Tracker");
        System.out.println("Manage rental properties, tenants,");
        System.out.println("tenancies and rental payments.");
        System.out.println("Each registered user has separate records.");
    }

    private void displayMenu() {
        System.out.println("\n==================================");
        System.out.println("       MULTI-USER RENTAL TRACKER");
        System.out.println("==================================");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Application information");
        System.out.println("0. Exit");
        System.out.println("==================================");
    }
}

