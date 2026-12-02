
package tech.kood.rentaltracker.cli;

import tech.kood.rentaltracker.model.Rental;
import tech.kood.rentaltracker.model.Tenant;
import tech.kood.rentaltracker.model.Tenancy;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.service.RentalService;
import tech.kood.rentaltracker.service.TenantService;
import tech.kood.rentaltracker.service.TenancyService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class DashboardMenu {

    private final Scanner scanner;
    private final User loggedInUser;
    private final RentalService rentalService;
    private final TenantService tenantService;
    private final TenancyService tenancyService;

    public DashboardMenu(Scanner scanner, User loggedInUser) {
        this.scanner = scanner;
        this.loggedInUser = loggedInUser;
        this.rentalService = new RentalService();
        this.tenantService = new TenantService();
        this.tenancyService = new TenancyService();
    }

    public void start() {
        boolean running = true;

        while (running) {
            displayDashboard();

            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addRental();
                case "2" -> viewRentals();
                case "3" -> addTenant();
                case "4" -> viewTenants();
                case "5" -> createTenancy();
                case "6" -> viewTenancies();
                case "0" -> {
                    System.out.println("Logging out...");
                    running = false;
                }
                default -> System.out.println(
                        "Invalid choice. Please try again."
                );
            }
        }
    }

    private void addRental() {
        System.out.println("\n========== ADD RENTAL PROPERTY ==========");

        try {
            System.out.print("Enter property name: ");
            String propertyName = scanner.nextLine().trim();

            System.out.print("Enter unit number: ");
            String unitNumber = scanner.nextLine().trim();

            System.out.print("Enter monthly rent: KSh ");
            BigDecimal monthlyRent =
                    new BigDecimal(scanner.nextLine().trim());

            Rental rental = rentalService.addRental(
                    loggedInUser.id(),
                    propertyName,
                    unitNumber,
                    monthlyRent
            );

            System.out.println("\nProperty added successfully!");
            System.out.println("Property: " + rental.propertyName());
            System.out.println("Unit: " + rental.unitNumber());
            System.out.println(
                    "Monthly rent: KSh " + rental.monthlyRent()
            );

        } catch (NumberFormatException exception) {
            System.out.println("Invalid rent amount.");
        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "Could not add property: " + exception.getMessage()
            );
        } catch (SQLException exception) {
            System.out.println(
                    "Database error: " + exception.getMessage()
            );
        }
    }

    private void viewRentals() {
        System.out.println("\n========== MY RENTAL PROPERTIES ==========");

        try {
            List<Rental> rentals =
                    rentalService.getRentalsByOwner(loggedInUser.id());

            if (rentals.isEmpty()) {
                System.out.println(
                        "You have not added any properties yet."
                );
                return;
            }

            for (int i = 0; i < rentals.size(); i++) {
                Rental rental = rentals.get(i);

                System.out.println("\nProperty " + (i + 1));
                System.out.println("Name: " + rental.propertyName());
                System.out.println("Unit: " + rental.unitNumber());
                System.out.println(
                        "Monthly rent: KSh " + rental.monthlyRent()
                );
                System.out.println("Rental ID: " + rental.id());
            }

            System.out.println("\nTotal properties: " + rentals.size());

        } catch (SQLException exception) {
            System.out.println(
                    "Could not retrieve properties: " + exception.getMessage()
            );
        }
    }

    private void addTenant() {
        System.out.println("\n========== REGISTER NEW TENANT ==========");

        try {
            System.out.print("Enter tenant's full name: ");
            String fullName = scanner.nextLine().trim();

            System.out.print("Enter tenant's phone number: ");
            String phoneNumber = scanner.nextLine().trim();

            System.out.print("Enter tenant's email: ");
            String email = scanner.nextLine().trim();

            Tenant tenant = tenantService.addTenant(
                    loggedInUser.id(),
                    fullName,
                    phoneNumber,
                    email
            );

            System.out.println("\nTenant registered successfully!");
            System.out.println("Name: " + tenant.fullName());
            System.out.println("Phone: " + tenant.phoneNumber());
            System.out.println("Email: " + tenant.email());
            System.out.println("Tenant ID: " + tenant.id());

        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "Could not register tenant: " + exception.getMessage()
            );
        } catch (SQLException exception) {
            System.out.println(
                    "Database error: " + exception.getMessage()
            );
        }
    }

    private void viewTenants() {
        System.out.println("\n========== MY REGISTERED TENANTS ==========");

        try {
            List<Tenant> tenants =
                    tenantService.getTenantsByOwner(loggedInUser.id());

            if (tenants.isEmpty()) {
                System.out.println(
                        "You have not registered any tenants yet."
                );
                return;
            }

            for (int i = 0; i < tenants.size(); i++) {
                Tenant tenant = tenants.get(i);

                System.out.println("\nTenant " + (i + 1));
                System.out.println("Name: " + tenant.fullName());
                System.out.println("Phone: " + tenant.phoneNumber());
                System.out.println("Email: " + tenant.email());
                System.out.println("Tenant ID: " + tenant.id());
            }

            System.out.println("\nTotal tenants: " + tenants.size());

        } catch (SQLException exception) {
            System.out.println(
                    "Could not retrieve tenants: " + exception.getMessage()
            );
        }
    }

    private void createTenancy() {
        System.out.println("\n========== CREATE NEW TENANCY ==========");

        try {
            List<Rental> rentals =
                    rentalService.getRentalsByOwner(loggedInUser.id());

            if (rentals.isEmpty()) {
                System.out.println(
                        "You must add a rental property first."
                );
                return;
            }

            System.out.println("\nSELECT RENTAL PROPERTY");

            for (int i = 0; i < rentals.size(); i++) {
                Rental rental = rentals.get(i);

                System.out.println(
                        (i + 1) + ". " + rental.propertyName()
                                + " - Unit " + rental.unitNumber()
                );
            }

            System.out.print("Select rental number: ");
            int rentalChoice = Integer.parseInt(
                    scanner.nextLine().trim()
            );

            if (rentalChoice < 1 || rentalChoice > rentals.size()) {
                System.out.println("Invalid rental selection.");
                return;
            }

            Rental selectedRental = rentals.get(rentalChoice - 1);

            List<Tenant> tenants =
                    tenantService.getTenantsByOwner(loggedInUser.id());

            if (tenants.isEmpty()) {
                System.out.println(
                        "You must register a tenant first."
                );
                return;
            }

            System.out.println("\nSELECT TENANT");

            for (int i = 0; i < tenants.size(); i++) {
                Tenant tenant = tenants.get(i);

                System.out.println(
                        (i + 1) + ". " + tenant.fullName()
                                + " - " + tenant.phoneNumber()
                );
            }

            System.out.print("Select tenant number: ");
            int tenantChoice = Integer.parseInt(
                    scanner.nextLine().trim()
            );

            if (tenantChoice < 1 || tenantChoice > tenants.size()) {
                System.out.println("Invalid tenant selection.");
                return;
            }

            Tenant selectedTenant = tenants.get(tenantChoice - 1);

            System.out.println("\nSelected property: "
                    + selectedRental.propertyName()
                    + " - Unit " + selectedRental.unitNumber());

            System.out.println("Selected tenant: "
                    + selectedTenant.fullName());

            System.out.print("Enter tenancy start date (YYYY-MM-DD): ");
            LocalDate startDate = LocalDate.parse(
                    scanner.nextLine().trim()
            );

            System.out.print(
                    "Enter tenancy end date (YYYY-MM-DD), "
                            + "or press Enter if ongoing: "
            );

            String endDateInput = scanner.nextLine().trim();

            LocalDate endDate = endDateInput.isEmpty()
                    ? null
                    : LocalDate.parse(endDateInput);

            System.out.print("Enter agreed monthly rent: KSh ");
            BigDecimal monthlyRent = new BigDecimal(
                    scanner.nextLine().trim()
            );

            Tenancy tenancy = tenancyService.createTenancy(
                    loggedInUser.id(),
                    selectedRental.id(),
                    selectedTenant.id(),
                    startDate,
                    endDate,
                    monthlyRent
            );

            System.out.println("\nTenancy created successfully!");
            System.out.println("Tenancy ID: " + tenancy.id());
            System.out.println("Property: "
                    + selectedRental.propertyName());
            System.out.println("Tenant: "
                    + selectedTenant.fullName());
            System.out.println("Start date: " + tenancy.startDate());
            System.out.println("End date: "
                    + (tenancy.endDate() == null
                    ? "Ongoing" : tenancy.endDate()));
            System.out.println("Monthly rent: KSh "
                    + tenancy.monthlyRent());

        } catch (NumberFormatException exception) {
            System.out.println(
                    "Invalid number. Please enter a valid selection or rent."
            );
        } catch (DateTimeParseException exception) {
            System.out.println(
                    "Invalid date. Use the format YYYY-MM-DD."
            );
        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "Could not create tenancy: " + exception.getMessage()
            );
        } catch (SQLException exception) {
            System.out.println(
                    "Database error: " + exception.getMessage()
            );
        }
    }

    private void viewTenancies() {
        System.out.println("\n========== MY TENANCY RECORDS ==========");

        try {
            List<Tenancy> tenancies =
                    tenancyService.getTenanciesByOwner(loggedInUser.id());

            if (tenancies.isEmpty()) {
                System.out.println(
                        "You have not created any tenancies yet."
                );
                return;
            }

            for (int i = 0; i < tenancies.size(); i++) {
                Tenancy tenancy = tenancies.get(i);

                System.out.println("\nTenancy " + (i + 1));
                System.out.println("Tenancy ID: " + tenancy.id());
                System.out.println("Rental ID: " + tenancy.rentalId());
                System.out.println("Tenant ID: " + tenancy.tenantId());
                System.out.println("Start date: " + tenancy.startDate());
                System.out.println("End date: "
                        + (tenancy.endDate() == null
                        ? "Ongoing" : tenancy.endDate()));
                System.out.println("Monthly rent: KSh "
                        + tenancy.monthlyRent());
                System.out.println("Status: "
                        + (tenancy.isActive() ? "Active" : "Ended"));
            }

            System.out.println(
                    "\nTotal tenancy records: " + tenancies.size()
            );

        } catch (SQLException exception) {
            System.out.println(
                    "Could not retrieve tenancies: " + exception.getMessage()
            );
        }
    }

    private void displayDashboard() {
        System.out.println("\n==================================");
        System.out.println("       RENTAL TRACKER DASHBOARD");
        System.out.println("==================================");
        System.out.println("Logged in as: " + loggedInUser.username());
        System.out.println("----------------------------------");
        System.out.println("1. Add rental property");
        System.out.println("2. View my properties");
        System.out.println("3. Register new tenant");
        System.out.println("4. View my tenants");
        System.out.println("5. Create new tenancy");
        System.out.println("6. View my tenancies");
        System.out.println("0. Logout");
        System.out.println("==================================");
    }
}

