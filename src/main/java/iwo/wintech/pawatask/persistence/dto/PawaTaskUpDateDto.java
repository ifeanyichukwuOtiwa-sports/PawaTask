package iwo.wintech.pawatask.persistence.dto;

import iwo.wintech.pawatask.entity.Priority;

import java.time.LocalDateTime;

public record PawaTaskUpDateDto(
        String title,
        String description,
        LocalDateTime dueDate,
        Priority priority,
        boolean isPublic
) {
}
