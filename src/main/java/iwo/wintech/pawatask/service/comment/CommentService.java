package iwo.wintech.pawatask.service.comment;

import iwo.wintech.pawatask.persistence.dto.CommentDto;

import java.util.List;
import java.util.UUID;

public interface CommentService {
    void addComment(CommentDto dto);
    List<CommentDto> getCommentsForTask(UUID taskId);
}
