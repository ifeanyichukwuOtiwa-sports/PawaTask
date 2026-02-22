package iwo.wintech.pawatask.persistence.dto;

import java.util.UUID;

public record PawaUserDto(
        UUID userId,
        String firstName,
        String lastName,
        String username
) {
}
