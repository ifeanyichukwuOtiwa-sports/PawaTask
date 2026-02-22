package iwo.wintech.pawatask.service.comment;

import iwo.wintech.pawatask.entity.Comment;
import iwo.wintech.pawatask.persistence.comment.CommentRepository;
import iwo.wintech.pawatask.persistence.dto.CommentDto;
import iwo.wintech.pawatask.service.mapper.PawaTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@RequiredArgsConstructor
@Service
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PawaTaskMapper mapper;
    private final Supplier<UUID> uuidSupplier;
    @Override
    public void addComment(final CommentDto dto) {
        final Comment comment = Comment.builder()
                .taskId(dto.taskId())
                .content(dto.content())
                .authorId(dto.authorId())
                .id(uuidSupplier.get())
                .createdAt(LocalDateTime.now())
                .build();
        commentRepository.save(comment);
    }

    @Override
    public List<CommentDto> getCommentsForTask(final UUID taskId) {
        final List<Comment> comments = commentRepository.findAllByTaskId(taskId, false);

        return comments.stream()
                .map(mapper::toDto)
                .toList();
    }
}
