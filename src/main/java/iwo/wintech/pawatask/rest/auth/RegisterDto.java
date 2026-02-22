package iwo.wintech.pawatask.rest.auth;

public record RegisterDto(
        String firstName,
        String lastName,
        String username,
        String password
) {
}
