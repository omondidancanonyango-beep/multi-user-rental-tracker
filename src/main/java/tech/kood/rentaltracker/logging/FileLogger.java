
package tech.kood.rentaltracker.logging;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class FileLogger {

    private static final String LOG_PATH =
            System.getenv().getOrDefault(
                    "RENTAL_LOG_PATH",
                    "./logs"
            );

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private FileLogger() {
    }

    public static void info(String message) {
        write("INFO", message);
    }

    public static void error(String message, Exception exception) {
        write("ERROR", message + " - " + exception.getMessage());
    }

    private static void write(String level, String message) {
        try {
            Path directory = Path.of(LOG_PATH);
            Files.createDirectories(directory);

            Path logFile = directory.resolve("rental-tracker.log");

            String entry = String.format(
                    "[%s] [%s] %s%n",
                    LocalDateTime.now().format(FORMATTER),
                    level,
                    message
            );

            Files.writeString(
                    logFile,
                    entry,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            System.err.println("Could not write application log: "
                    + e.getMessage());
        }
    }
}

