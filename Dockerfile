# Use Java 21 runtime
FROM eclipse-temurin:21-jre

# Set working directory
WORKDIR /app

# Copy the built application JAR
COPY target/multi-user-rental-tracker-1.0-SNAPSHOT.jar app.jar

# Create directories for database and logs
RUN mkdir -p /app/data /app/logs

# Configure database and log locations
ENV RENTAL_DB_PATH=/app/data/rental_tracker.db
ENV RENTAL_LOG_PATH=/app/logs

# Start the application
ENTRYPOINT ["java", "-jar", "app.jar"]
