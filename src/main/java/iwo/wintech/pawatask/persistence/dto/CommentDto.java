package iwo.wintech.pawatask.persistence.dto;

import lombok.Builder;
import lombok.With;

import java.util.UUID;

@With
@Builder(toBuilder = true)
public record CommentDto(
        String content,
        UUID taskId,
        UUID authorId
) {
}
