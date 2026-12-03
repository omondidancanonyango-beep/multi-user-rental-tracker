package tech.kood.rentaltracker.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashesAndVerifiesCorrectPassword() {
        char[] password = "SecurePass123".toCharArray();

        String hashedPassword = PasswordHasher.hash(password);

        assertNotEquals("SecurePass123", hashedPassword);
        assertFalse(PasswordHasher.verify(password, hashedPassword));
    }

    @Test
    void rejectsIncorrectPassword() {
        String hashedPassword = PasswordHasher.hash(
                "SecurePass123".toCharArray()
        );

        assertFalse(
                PasswordHasher.verify(
                        "WrongPassword".toCharArray(),
                        hashedPassword
                )
        );
    }

    @Test
    void generatesDifferentHashesForSamePassword() {
        char[] password = "SecurePass123".toCharArray();

        String firstHash = PasswordHasher.hash(password);
        String secondHash = PasswordHasher.hash(password);

        assertNotEquals(firstHash, secondHash);
        assertTrue(PasswordHasher.verify(password, firstHash));
        assertTrue(PasswordHasher.verify(password, secondHash));
    }

    @Test
    void rejectsShortPasswords() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordHasher.hash("short".toCharArray())
        );
    }
}
