package iwo.wintech.pawatask.entity;

import lombok.Builder;
import lombok.With;

import java.time.LocalDateTime;
import java.util.UUID;

@With
@Builder(toBuilder = true)
public record Comment(
        UUID id,
        UUID taskId,
        UUID authorId,
        String content,
        LocalDateTime createdAt,
        boolean isHidden
) {
}
