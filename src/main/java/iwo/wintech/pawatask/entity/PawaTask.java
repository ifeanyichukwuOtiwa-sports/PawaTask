package iwo.wintech.pawatask.entity;

import lombok.Builder;
import lombok.With;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@With
public record PawaTask(
        UUID id,
        UUID userId,
        String title,
        String description,
        LocalDateTime dueDate,
        Priority priority,
        boolean isPublic,
        boolean isDeleted,
        LocalDateTime createdAt,
        LocalDateTime lastModified,
        boolean completed
) {
}
