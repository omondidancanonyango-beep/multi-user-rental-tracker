  Multi-User Rental Tracker

  1. Project Overview

Multi-User Rental Tracker is a Java-based command-line application designed to help property owners manage rental properties, tenants, tenancies, and rental payments.

The system supports multiple users, with each user managing their own rental records.

  2. Main Features

- User registration and login.
- Secure password hashing using PBKDF2.
- Add and view rental properties.
- Register and manage tenants.
- Create and manage tenancies.
- Record and view rental payments.
- Owner-based data access.
- SQLite database integration.
- Application logging to a persistent log file.
- Docker containerization.
- Automated testing and Continuous Integration using GitHub Actions.

  3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| Maven | Build and dependency management |
| SQLite | Database storage |
| JDBC | Database connectivity |
| JUnit 5 | Automated testing |
| JaCoCo | Test coverage reporting |
| Git and GitHub | Version control |
| GitHub Actions | Continuous Integration |
| Docker | Application containerization |
| Docker Compose | Container and volume management |

   4. Project Structure

```text
multi-user-rental-tracker/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── tech/kood/rentaltracker/
│   │           ├── cli/
│   │           ├── database/
│   │           ├── logging/
│   │           ├── model/
│   │           ├── repository/
│   │           ├── security/
│   │           ├── service/
│   │           └── Main.java
│   │
│   └── test/
│       ├── java/
│       └── resources/
│
├── Dockerfile
├── compose.yaml
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

  5. Requirements

   For Docker execution

- Git.
- Docker Desktop with Docker Compose.
- An internet connection for the initial image downloads and build.

Java and Maven do not need to be installed on the host computer when using Docker.** The Dockerfile provides the Java and Maven build environment.

  For local development

- Java Development Kit (JDK) 21.
- Git.

The Maven Wrapper is included, so a separate Maven installation is not required.

  6. Running the Application Using Docker (Recommended)

This method allows a developer to clone, build, and run the application without installing Java or Maven locally.

  Step 1: Clone the repository

```bash
git clone https://github.com/omondidancanonyango-beep/multi-user-rental-tracker.git
```

   Step 2: Navigate into the project directory

```bash
cd multi-user-rental-tracker
```

  Step 3: Build the Docker image

```bash
docker compose build
```

Docker uses the multi-stage Dockerfile to build the Java application and create the runtime image.

  Step 4: Start the application

```bash
docker compose run --rm app
```

The application menu appears in the terminal.

Users can register, log in, and manage their rental records through the command-line interface.

Enter `0` at the appropriate menu to exit.

  Step 5: Run the application again

```bash
docker compose run --rm app
```

Log in using the previously registered account to access saved rental records.

  Step 6: Rebuild the image when necessary

```bash
docker compose build
```

Run the application again:

```bash
docker compose run --rm app
```

Database records are retained because they are stored in a Docker named volume rather than inside the application container.

  7. Running the Application Locally

For developers who prefer to build and run the application directly on their computers:

   Clone the repository

```bash
git clone https://github.com/omondidancanonyango-beep/multi-user-rental-tracker.git
```

Navigate into the project:

```bash
cd multi-user-rental-tracker
```

Build the project:

```bash
./mvnw clean package
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

Run the application:

```bash
java -jar target/multi-user-rental-tracker-1.0-SNAPSHOT.jar
```

## 8. Running Automated Tests

Run all automated tests using:

```bash
./mvnw clean test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

Run the full verification lifecycle:

```bash
./mvnw clean verify
```

## 9. Test Coverage

The project uses JaCoCo to generate test coverage reports.

Generate the report:

```bash
./mvnw clean verify
```

On Windows:

```powershell
.\mvnw.cmd clean verify
```

The HTML coverage report is generated at:

```text
target/site/jacoco/index.html
```

The report can be opened in a web browser.

The GitHub Actions workflow also uploads the JaCoCo report as a downloadable build artifact.

  10. Continuous Integration

GitHub Actions automatically builds and tests the project when changes are pushed to a branch and when a pull request targets the `main` branch.

The CI workflow:

1. Checks out the source code.
2. Sets up Java 21.
3. Executes the Maven Wrapper.
4. Compiles the application.
5. Runs automated tests.
6. Generates the JaCoCo coverage report.
7. Uploads the coverage report as a downloadable artifact.

The build and test process helps detect compilation errors and failing tests before changes are integrated.

GitHub Actions:

https://github.com/omondidancanonyango-beep/multi-user-rental-tracker/actions

  Branch Protection

The GitHub `main` branch is protected through repository rules.

- Pull requests are required before merging.
- The required `Build and Test` status check must pass.
- Direct pushes to the protected branch are rejected.
- Changes are reviewed through pull requests.

   11. Persistent Storage

Docker Compose uses two named volumes:

| Volume | Purpose |
|---|---|
| `rental-data` | Stores the SQLite database |
| `rental-logs` | Stores application log files |

The database is stored inside the container at:

```text
/app/data/rental_tracker.db
```

Application logs are stored at:

```text
/app/logs/rental-tracker.log
```

The volumes preserve database records and log files when application containers are stopped or removed.

To stop the Compose environment:

```bash
docker compose down
```

 Important: Avoid `docker compose down -v` when you want to preserve application data because this command removes the named volumes.

  12. Environment Configuration

The application supports configurable database and log paths through environment variables.

| Variable | Purpose | Docker Compose value |
|---|---|---|
| `RENTAL_DB_PATH` | SQLite database location | `/app/data/rental_tracker.db` |
| `RENTAL_LOG_PATH` | Application log directory | `/app/logs` |

The default local database path is:

```text
./data/rental_tracker.db
```

The default local log directory is:

```text
./logs
```

Docker Compose provides the environment variables to the application at runtime.

Changing the configured database path changes the location where the application creates or accesses its SQLite database.

  13. Application Logging

The application uses a file-based logging utility.

The logger records:

- Application startup.
- Successful database initialization.
- Normal application shutdown.
- Database initialization failures.

The log directory can be configured using the `RENTAL_LOG_PATH` environment variable.

In Docker, logs are stored in the `rental-logs` named volume to preserve them beyond the lifetime of an individual container.

  14. Database Configuration

The application uses an embedded SQLite database.

The database path can be configured using:

```text
RENTAL_DB_PATH
```

The default local path is:

```text
./data/rental_tracker.db
```

Foreign-key enforcement and SQLite busy timeout are configured when opening database connections.

  15. Security

- Passwords are hashed using PBKDF2WithHmacSHA256.
- Random salts are generated for password hashing.
- Database access is scoped to the authenticated property owner through the application services and repositories.
- GitHub branch protection helps prevent unverified changes from entering the `main` branch.


16. Future Improvements

Potential future enhancements include:

- Graphical user interface.
- Automatic M-Pesa payment integration.
- Rental payment reminders.
- Financial reporting and analytics.
- Exporting payment records to PDF and Excel.
- Cloud database integration.
- Role-based access control.


17. Author

 Project: Multi-User Rental Tracker

 Repository:

https://github.com/omondidancanonyango-beep/multi-user-rental-tracker

Developed using Java, SQLite, Maven, Docker, and GitHub Actions.