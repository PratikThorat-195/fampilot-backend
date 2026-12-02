
package fampilot_backend.auth.controller;

import fampilot_backend.auth.dto.LoginRequest;
import fampilot_backend.auth.dto.LoginResponse;
import fampilot_backend.auth.dto.RegistrationRequest;
import fampilot_backend.auth.dto.RegistrationResponse;

import fampilot_backend.auth.service.LoginService;
import fampilot_backend.auth.service.RegistrationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;
    private final SecurityContextRepository securityContextRepository;

    // Spring injects all three required dependencies.
    public AuthController(
            RegistrationService registrationService,
            LoginService loginService,
            SecurityContextRepository securityContextRepository) {

        this.registrationService = registrationService;
        this.loginService = loginService;
        this.securityContextRepository = securityContextRepository;
    }

    // Existing registration endpoint.
    @PostMapping("/api/auth/register")
    public RegistrationResponse register(
            @Valid @RequestBody RegistrationRequest request) {

        registrationService.register(request);

        RegistrationResponse response = new RegistrationResponse();
        response.setMessage("Registration successful");
        response.setEmail(request.getEmail());

        return response;
    }

    // New login endpoint.
    @PostMapping("/api/auth/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {

        // Step 1: Verify the user's credentials.
        Authentication authentication = loginService.authenticate(request);

        // Step 2: Create a new SecurityContext for this authenticated user.
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        // Step 3: Store the authenticated user's identity in the context.
        context.setAuthentication(authentication);

        // Step 4: Set the context for the current request.
        SecurityContextHolder.setContext(context);

        // Step 5: Persist the context in the HTTP session.
        // This allows the user to remain authenticated on later requests.
        securityContextRepository.saveContext(
                context,
                servletRequest,
                servletResponse
        );

        // Step 6: Return safe user profile information.
        return loginService.createLoginResponse(authentication);
    }
}
