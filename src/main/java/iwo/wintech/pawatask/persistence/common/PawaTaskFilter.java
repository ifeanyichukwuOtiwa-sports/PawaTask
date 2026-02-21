package iwo.wintech.pawatask.persistence.common;

import iwo.wintech.pawatask.entity.Priority;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record PawaTaskFilter(
        UUID userId,
        UUID taskId,
        Priority priority,
        Boolean completed,
        Boolean isPublic,
        LocalDateTime dueFrom,
        LocalDateTime dueTo
) {
}
