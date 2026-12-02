
package tech.kood.rentaltracker.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuTest {

    @Test
    void displaysMenuAndExitsWhenZeroIsEntered() {
        ByteArrayInputStream input = new ByteArrayInputStream(
                "0\n".getBytes(StandardCharsets.UTF_8)
        );

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        System.setIn(input);
        System.setOut(new PrintStream(output));

        try {
            new MainMenu().start();
        } finally {
            System.setIn(System.in);
            System.setOut(System.out);
        }

        String result = output.toString();

        assertTrue(result.contains("MULTI-USER RENTAL TRACKER"));
        assertTrue(result.contains("1. Register"));
        assertTrue(result.contains("2. Login"));
        assertTrue(result.contains("Thank you for using Rental Tracker"));
    }
}

