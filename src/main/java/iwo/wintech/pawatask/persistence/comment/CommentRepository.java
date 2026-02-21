package iwo.wintech.pawatask.persistence.comment;

import iwo.wintech.pawatask.entity.Comment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommentRepository {
    void save(Comment comment);
    Optional<Comment> findById(UUID id);
    List<Comment> findAllByTaskId(UUID taskId, boolean includeHidden);
    void updateHiddenStatus(UUID commentId, boolean isHidden);
}
