package iwo.wintech.pawatask.entity;

import lombok.Builder;

import java.util.UUID;

@Builder
public record PawaUser(
        UUID id,
        String firstName,
        String lastName,
        String username,
        String password,
        String createdAt
) {
}
