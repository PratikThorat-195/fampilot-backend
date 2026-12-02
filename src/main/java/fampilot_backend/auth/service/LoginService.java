
package fampilot_backend.auth.service;

import fampilot_backend.auth.dto.LoginRequest;
import fampilot_backend.auth.dto.LoginResponse;
import fampilot_backend.auth.entity.User;
import fampilot_backend.auth.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;

    // Constructor injection: Spring provides these dependencies.
    public LoginService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    // Verifies the supplied email and password.
    // If credentials are invalid, Spring Security throws an authentication exception.
    public Authentication authenticate(LoginRequest request) {

        // Normalize email in the same way as registration.
        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Create an authentication request containing the email and raw password.
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        normalizedEmail,
                        request.getPassword()
                );

        // AuthenticationManager checks the credentials using UserDetailsService
        // and the configured PasswordEncoder.
        return authenticationManager.authenticate(authenticationToken);
    }

    // Builds a safe response containing profile details, never the password hash.
    public LoginResponse createLoginResponse(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Authenticated user could not be found"
                        )
                );

        return new LoginResponse(
                "Login successful",
                user.getEmail(),
                user.getFirstName(),
                user.getLastName()
        );
    }
}
