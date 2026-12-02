
package fampilot_backend.auth.dto;

// DTO used to send successful login information to the frontend.
public class LoginResponse {

    private String message;
    private String email;
    private String firstName;
    private String lastName;

    // Default constructor.
    public LoginResponse() {
    }

    // Constructor to initialize the login response.
    public LoginResponse(
            String message,
            String email,
            String firstName,
            String lastName) {

        this.message = message;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Returns the response message.
    public String getMessage() {
        return message;
    }

    // Returns the user's email.
    public String getEmail() {
        return email;
    }

    // Returns the user's first name.
    public String getFirstName() {
        return firstName;
    }

    // Returns the user's last name.
    public String getLastName() {
        return lastName;
    }
}
