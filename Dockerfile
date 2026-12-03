
# Stage 1: Build the Java application
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration and wrapper
COPY pom.xml .
COPY mvnw .
COPY .mvn/ .mvn/

# Copy application source code
COPY src/ src/

# Build the executable application JAR
RUN chmod +x mvnw && ./mvnw -B clean package

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the executable JAR from the build stage
COPY --from=build /app/target/multi-user-rental-tracker-1.0-SNAPSHOT.jar app.jar

# Create storage directories
RUN mkdir -p /app/data /app/logs

# Configure database and log paths
ENV RENTAL_DB_PATH=/app/data/rental_tracker.db
ENV RENTAL_LOG_PATH=/app/logs

# Start the application
ENTRYPOINT ["java", "-jar", "app.jar"]

