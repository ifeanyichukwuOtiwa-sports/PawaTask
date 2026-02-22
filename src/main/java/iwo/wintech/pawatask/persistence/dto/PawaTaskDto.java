package iwo.wintech.pawatask.persistence.dto;

import iwo.wintech.pawatask.entity.Priority;
import lombok.Builder;
import lombok.With;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder(toBuilder = true)
@With
public record PawaTaskDto(
        UUID id,
        UUID userId,
        String title,
        String description,
        LocalDateTime dueDate,
        Priority priority,
        boolean isPublic,
        boolean completed
) {
}
