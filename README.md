  Multi-User Rental Tracker

1. Project Overview

Multi-User Rental Tracker is a Java-based desktop command-line application designed to help property owners manage rental properties, tenants, tenancies, and rental payments.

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

To build and run the application locally, install:

- Java Development Kit (JDK) 21.
- Git.
- Docker Desktop (for containerized execution).

The Maven Wrapper is included, so a separate Maven installation is not required.

6. Running the Application Locally

Clone the repository:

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

On Windows PowerShell, use:

```powershell
.\mvnw.cmd clean package
```

Run the application:

```bash
java -jar target/multi-user-rental-tracker-1.0-SNAPSHOT.jar
```

7. Running Automated Tests

Run all automated tests using:

```bash
./mvnw clean test
```

On Windows:

```powershell
.\mvnw.cmd clean test
```

Run the full verification lifecycle:

```bash
./mvnw clean verify
```

8. Test Coverage

The project uses JaCoCo to generate test coverage reports.

Generate the report:

```bash
./mvnw clean verify
```

The HTML coverage report is generated at:

```text
target/site/jacoco/index.html
```

The report can be opened in a web browser.

9. Continuous Integration

GitHub Actions automatically builds and tests the project whenever changes are pushed to the main branch or a pull request targets the main branch.

The CI workflow:

1. Checks out the source code.
2. Sets up Java 21.
3. Executes the Maven Wrapper.
4. Compiles the application.
5. Runs automated tests.
6. Uploads the JaCoCo coverage report as a downloadable artifact.

GitHub Actions:

https://github.com/omondidancanonyango-beep/multi-user-rental-tracker/actions

Branch Protection

The main branch is protected through GitHub repository rules.

- Pull requests are required before merging.
- The required Build and Test status check must pass.
- Changes are reviewed through pull requests rather than pushed directly to main.

10. Running with Docker

Build the Docker image:

```bash
docker build -t rental-tracker .
```

Start the application:

```bash
docker compose run --rm app
```

The application menu appears in the terminal. Enter `0` to exit.

11. Persistent Storage

Docker Compose uses two named volumes:

| Volume | Purpose |
|---|---|
| rental-data | Stores the SQLite database |
| rental-logs | Stores application log files |

The database is stored inside the container at:

```text
/app/data/rental_tracker.db
```

Application logs are stored at:

```text
/app/logs/rental-tracker.log
```

The volumes preserve database records and log files when containers are stopped or removed.

To stop the Compose environment:

```bash
docker compose down
```

Important: Avoid `docker compose down -v` when you want to preserve application data because it removes named volumes.

12. Application Logging

The application uses a file-based logging utility.

The logger records:

- Application startup.
- Successful database initialization.
- Normal application shutdown.
- Database initialization failures.

The log directory can be configured using the `RENTAL_LOG_PATH` environment variable.

The default local directory is:

```text
./logs
```

13. Database Configuration

The application uses an embedded SQLite database.

The database path can be configured using:

```text
RENTAL_DB_PATH
```

The default path is:

```text
./data/rental_tracker.db
```

Foreign-key enforcement and SQLite busy timeout are configured when opening database connections.

14. Security

- Passwords are hashed using PBKDF2WithHmacSHA256.
- Random salts are generated for password hashing.
- Database access is scoped to the authenticated property owner through the application services and repositories.
- GitHub branch protection helps prevent unverified changes from entering the main branch.

15. Future Improvements

Potential future enhancements include:

- Graphical user interface.
- Automatic M-Pesa payment integration.
- Rental payment reminders.
- Financial reporting and analytics.
- Exporting payment records to PDF and Excel.
- Cloud database integration.
- Role-based access control.

16. Author

Project: Multi-User Rental Tracker

Repository:
https://github.com/omondidancanonyango-beep/multi-user-rental-tracker



Developed using Java, SQLite, Maven, Docker, and GitHub Actions.
