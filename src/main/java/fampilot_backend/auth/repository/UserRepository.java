package fampilot_backend.auth.repository;

import fampilot_backend.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;


public interface UserRepository extends JpaRepository<User, UUID> {
boolean existsByEmail(String email);

    // Retrieves a user using their email address.
// Optional means the user may or may not exist.
    Optional<User> findByEmail(String email);

}
