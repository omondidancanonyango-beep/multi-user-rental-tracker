
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.UserCredentialRepository;
import tech.kood.rentaltracker.repository.UserRepository;
import tech.kood.rentaltracker.service.AuthenticationService;

import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    private final AuthenticationService authenticationService =
            new AuthenticationService();

    private final UserRepository userRepository =
            new UserRepository();

    private final UserCredentialRepository credentialRepository =
            new UserCredentialRepository();

    private String uniqueUsername() {
        return "auth_user_" + UUID.randomUUID();
    }

    private String uniqueEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    @Test
    void registerUserSuccessfully() throws SQLException {
        String username = uniqueUsername();
        String email = uniqueEmail();
        char[] password = "SecurePass123".toCharArray();

        User user = authenticationService.register(
                username,
                email,
                password
        );

        assertNotNull(user);
        assertEquals(username, user.username());
        assertEquals(email, user.email());

        assertTrue(
                credentialRepository.findPasswordHashByUserId(
                        user.id()
                ).isPresent()
        );
    }

    @Test
    void cannotRegisterDuplicateUsername() throws SQLException {
        String username = uniqueUsername();

        authenticationService.register(
                username,
                uniqueEmail(),
                "SecurePass123".toCharArray()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(
                        username,
                        uniqueEmail(),
                        "AnotherPass123".toCharArray()
                )
        );
    }

    @Test
    void cannotRegisterDuplicateEmail() throws SQLException {
        String email = uniqueEmail();

        authenticationService.register(
                uniqueUsername(),
                email,
                "SecurePass123".toCharArray()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(
                        uniqueUsername(),
                        email,
                        "AnotherPass123".toCharArray()
                )
        );
    }

    @Test
    void cannotRegisterWithShortPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(
                        uniqueUsername(),
                        uniqueEmail(),
                        "short".toCharArray()
                )
        );
    }

    @Test
    void loginSuccessfullyWithCorrectPassword()
            throws SQLException {

        String username = uniqueUsername();
        char[] password = "SecurePass123".toCharArray();

        User registeredUser = authenticationService.register(
                username,
                uniqueEmail(),
                password
        );

        var loggedInUser = authenticationService.login(
                username,
                password
        );

        assertTrue(loggedInUser.isPresent());
        assertEquals(registeredUser.id(), loggedInUser.get().id());
    }

    @Test
    void cannotLoginWithIncorrectPassword()
            throws SQLException {

        String username = uniqueUsername();

        authenticationService.register(
                username,
                uniqueEmail(),
                "SecurePass123".toCharArray()
        );

        var result = authenticationService.login(
                username,
                "WrongPassword123".toCharArray()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void cannotLoginWithUnregisteredUsername()
            throws SQLException {

        var result = authenticationService.login(
                uniqueUsername(),
                "SecurePass123".toCharArray()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void cannotLoginWhenUsernameIsBlank()
            throws SQLException {

        var result = authenticationService.login(
                " ",
                "SecurePass123".toCharArray()
        );

        assertTrue(result.isEmpty());
    }
}

