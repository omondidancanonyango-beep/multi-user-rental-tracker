
package tech.kood.rentaltracker;

import org.junit.jupiter.api.Test;
import tech.kood.rentaltracker.model.User;
import java.util.UUID;
import tech.kood.rentaltracker.repository.UserRepository;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {

    private final UserRepository repository =
            new UserRepository();

    @Test
    void saveAndFindUserById() throws SQLException {
        User user = User.create(
                "testuser_" + System.nanoTime(),
                "test_" + System.nanoTime() + "@example.com"
        );

        repository.save(user);

        var result = repository.findById(user.id());

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
    }

    @Test
    void findUserByUsername() throws SQLException {
        User user = User.create(
                "username_" + System.nanoTime(),
                "email_" + System.nanoTime() + "@example.com"
        );

        repository.save(user);

        var result = repository.findByUsername(user.username());

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
    }

    @Test
    void findUserByEmail() throws SQLException {
        User user = User.create(
                "user_" + System.nanoTime(),
                "email_" + System.nanoTime() + "@example.com"
        );

        repository.save(user);

        var result = repository.findByEmail(user.email());

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
    }

    @Test
    void returnEmptyWhenUserDoesNotExist() throws SQLException {
        var result = repository.findById(UUID.randomUUID());

        assertTrue(result.isEmpty());
    }

    @Test
    void deleteUserById() throws SQLException {
        User user = User.create(
                "delete_" + System.nanoTime(),
                "delete_" + System.nanoTime() + "@example.com"
        );

        repository.save(user);

        boolean deleted = repository.deleteById(user.id());

        assertTrue(deleted);
        assertTrue(repository.findById(user.id()).isEmpty());
    }
}
