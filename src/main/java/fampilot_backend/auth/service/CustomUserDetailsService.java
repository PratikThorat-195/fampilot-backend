
package fampilot_backend.auth.service;

import fampilot_backend.auth.entity.User;
import fampilot_backend.auth.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    // Repository used to retrieve registered users from MySQL.
    private final UserRepository userRepository;

    // Constructor injection: Spring automatically provides UserRepository.
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Spring Security calls this method when it needs to load a user.
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Normalize email so login is consistent with registration.
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        // Search for the user in the MySQL users table.
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Invalid email or password")
                );


        // Convert our database User entity into Spring Security UserDetails.
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities("ROLE_USER")
                .build();
    }
}
