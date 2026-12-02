
package tech.kood.rentaltracker.service;

import tech.kood.rentaltracker.model.User;
import tech.kood.rentaltracker.repository.UserCredentialRepository;
import tech.kood.rentaltracker.repository.UserRepository;
import tech.kood.rentaltracker.security.PasswordHasher;

import java.sql.SQLException;
import java.util.Optional;

public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserCredentialRepository credentialRepository;

    public AuthenticationService() {
        this.userRepository = new UserRepository();
        this.credentialRepository = new UserCredentialRepository();
    }

    public User register(
            String username,
            String email,
            char[] password
    ) throws SQLException {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (password == null || password.length < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException(
                    "Username is already registered."
            );
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        String passwordHash = PasswordHasher.hash(password);

        User user = User.create(username, email);

        userRepository.save(user);

        try {
            credentialRepository.save(user.id(), passwordHash);
        } catch (SQLException exception) {
            userRepository.deleteById(user.id());
            throw exception;
        }

        return user;
    }

    public Optional<User> login(
            String username,
            char[] password
    ) throws SQLException {

        if (username == null || username.isBlank()
                || password == null) {
            return Optional.empty();
        }

        Optional<User> userOptional =
                userRepository.findByUsername(username);

        if (userOptional.isEmpty()) {
            return Optional.empty();
        }

        User user = userOptional.get();

        Optional<String> storedHash =
                credentialRepository.findPasswordHashByUserId(
                        user.id()
                );

        if (storedHash.isEmpty()) {
            return Optional.empty();
        }

        boolean passwordMatches = PasswordHasher.verify(
                password,
                storedHash.get()
        );

        return passwordMatches
                ? Optional.of(user)
                : Optional.empty();
    }
}

