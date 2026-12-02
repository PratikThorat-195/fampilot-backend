
package fampilot_backend.auth.controller;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CsrfController {

    // Provides the CSRF token to the frontend or API client.
    @GetMapping("/api/auth/csrf")
    public CsrfToken getCsrfToken(CsrfToken csrfToken) {

        // Spring Security supplies the current request's CSRF token.
        return csrfToken;
    }
}
