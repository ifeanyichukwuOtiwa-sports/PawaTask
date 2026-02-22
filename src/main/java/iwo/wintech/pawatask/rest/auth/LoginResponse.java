package iwo.wintech.pawatask.rest.auth;

import lombok.Builder;

@Builder
public record LoginResponse(
        String token,
        String username,
        String userId
) {
}
