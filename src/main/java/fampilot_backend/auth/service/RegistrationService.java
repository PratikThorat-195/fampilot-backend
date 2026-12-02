
package fampilot_backend.auth.service;

// Import the RegistrationRequest DTO to receive registration data.
import fampilot_backend.auth.dto.RegistrationRequest;

// Import the User entity to create a new user record.
import fampilot_backend.auth.entity.User;

// Import custom exception for duplicate email addresses.
import fampilot_backend.auth.exception.EmailAlreadyExistsException;

// Import repository to interact with the MySQL users table.
import fampilot_backend.auth.repository.UserRepository;

// Import Spring Security's PasswordEncoder for password hashing.
import org.springframework.security.crypto.password.PasswordEncoder;

// Import annotation to register this class as a Spring service.
import org.springframework.stereotype.Service;

// Import Locale to normalize email consistently.
import java.util.Locale;

@Service
public class RegistrationService {

    // Repository dependency used to save and retrieve users.
    private final UserRepository userRepository;

    // PasswordEncoder dependency used to hash passwords securely.
    private final PasswordEncoder passwordEncoder;

    // Constructor-based dependency injection.
    // Spring automatically provides the required beans.
    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Main method responsible for registering a new user.
    public User register(RegistrationRequest request) {

        // Step 1: Normalize the email address.
        // trim() removes unnecessary spaces.
        // toLowerCase() makes email comparison case-consistent.
        // Locale.ROOT avoids locale-specific lowercase behavior.
        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Step 2: Check whether the normalized email already exists.
        // If it exists, stop registration and throw a custom exception.
        if (userRepository.existsByEmail(normalizedEmail)) {

            throw new EmailAlreadyExistsException(
                    "Email is already registered"
            );
        }

        // Step 3: Hash the original password using BCrypt.
        // Never store the original plain-text password in the database.
        String passwordHash = passwordEncoder.encode(
                request.getPassword()
        );

        // Step 4: Create a new User entity.
        User user = new User();

        // Step 5: Set the user's registration details.
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        // Store the normalized email instead of the original email.
        user.setEmail(normalizedEmail);

        // Store the BCrypt password hash, not the original password.
        user.setPasswordHash(passwordHash);

        // Step 6: Save the new user in the MySQL database.
        // JPA generates the UUID and invokes the @PrePersist callback.
        User savedUser = userRepository.save(user);

        // Step 7: Return the saved user entity to the caller.
        return savedUser;
    }
}
