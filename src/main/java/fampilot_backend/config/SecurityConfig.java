
package fampilot_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    // BCrypt securely hashes passwords before they are stored.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Provides AuthenticationManager to our LoginService.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    // Stores the authenticated user's SecurityContext in the HTTP session.
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // Allows requests from our React development server.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // React Vite frontend origin.
        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        // HTTP methods supported by our backend.
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        // Headers React can send, including the CSRF header.
        configuration.setAllowedHeaders(
                List.of("Content-Type", "X-XSRF-TOKEN", "Accept")
        );

        // Allows the browser to send session and CSRF cookies.
        configuration.setAllowCredentials(true);

        // Apply CORS rules to all API paths.
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // Main Spring Security configuration.
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                // Configure CSRF correctly for a JavaScript SPA.
                // This sets up CookieCsrfTokenRepository and the SPA request handler.
                .csrf(csrf -> csrf.spa())

                // Enable our CORS configuration.
                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource()
                ))

                // Use server-side sessions for login authentication.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                // Store the authenticated SecurityContext in the HTTP session.
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository())
                )

                // Define which endpoints are public and which are protected.
                .authorizeHttpRequests(auth -> auth

                        // Anyone can create an account.
                        .requestMatchers("/api/auth/register").permitAll()

                        // Anyone can submit login credentials.
                        .requestMatchers("/api/auth/login").permitAll()

                        // Anyone can obtain a CSRF token.
                        .requestMatchers("/api/auth/csrf").permitAll()

                        // All remaining endpoints require authentication.
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
