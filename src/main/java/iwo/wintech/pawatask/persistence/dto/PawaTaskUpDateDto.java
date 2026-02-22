package iwo.wintech.pawatask.persistence.dto;

import iwo.wintech.pawatask.entity.Priority;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PawaTaskUpDateDto(
        String title,
        String description,
        LocalDateTime dueDate,
        Priority priority,
        boolean isPublic
) {
}
