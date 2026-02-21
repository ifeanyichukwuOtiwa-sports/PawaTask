package iwo.wintech.pawatask.persistence.dto;

import lombok.With;

import java.util.UUID;

@With
public record CommentDto(
        String content,
        UUID taskId,
        UUID authorId
) {
}
