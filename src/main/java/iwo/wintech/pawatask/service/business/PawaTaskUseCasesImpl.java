package iwo.wintech.pawatask.service.business;

import iwo.wintech.pawatask.exception.ForbiddenException;
import iwo.wintech.pawatask.persistence.dto.CommentDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;
import iwo.wintech.pawatask.service.comment.CommentService;
import iwo.wintech.pawatask.service.pawatask.PawaTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class PawaTaskUseCasesImpl implements PawaTaskUseCases {
    private final PawaTaskService service;
    private final CommentService commentService;

    @Override
    public PawaTaskDto createTask(final PawaTaskDto dto, final UUID userId) {
        return service.createTask(dto, userId);
    }

    @Override
    public PawaTaskDto getTask(final UUID id, final UUID userId) {
        validateUserOwnsTask(userId, id);
        return service.getTask(id);
    }

    @Override
    public List<PawaTaskDto> findAllTasks(final UUID userId, final UUID id) {
        return service.findAllTasks(userId);
    }

    @Override
    public void updateTask(final UUID id, final PawaTaskUpDateDto dto, final UUID userId) {
        validateUserOwnsTask(userId, id);
        service.updateTask(id, dto);
    }

    @Override
    public void deleteTask(final UUID id, final UUID userId) {
        validateUserOwnsTask(userId, id);
        service.deleteTask(id);
    }

    @Override
    public void markAsCompleted(final UUID id, final UUID userId) {
        validateUserOwnsTask(userId, id);
        service.markAsCompleted(id, userId);
    }

    @Override
    public void addComment(final CommentDto dto, final UUID userId) {
        validateUserOwnsTask(userId, dto.taskId());
        commentService.addComment(dto);
    }

    @Override
    public List<CommentDto> getCommentsForTask(final UUID taskId, final UUID userId) {
        validateUserOwnsTask(userId, taskId);
        return commentService.getCommentsForTask(taskId);
    }

    private void validateUserOwnsTask(final UUID userId, final UUID taskId) {
        service.findTaskByUserAndTaskId(userId, taskId)
                .orElseThrow(() -> new ForbiddenException("Access denied: User does not own the task"));
    }
}
