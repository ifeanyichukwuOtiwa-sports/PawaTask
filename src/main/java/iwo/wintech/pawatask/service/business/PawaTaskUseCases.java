package iwo.wintech.pawatask.service.business;

import iwo.wintech.pawatask.persistence.dto.CommentDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;

import java.util.List;
import java.util.UUID;

public interface PawaTaskUseCases {
    PawaTaskDto createTask(PawaTaskDto dto, final UUID userId);
    PawaTaskDto getTask(UUID id, final UUID userId);
    List<PawaTaskDto> findAllTasks(UUID userId, final UUID id);
    void updateTask(UUID id, PawaTaskUpDateDto dto, final UUID userId);
    void deleteTask(UUID id, final UUID userId);
    void markAsCompleted(UUID id, UUID userId);
    void addComment(CommentDto dto, UUID userId);
    List<CommentDto> getCommentsForTask(UUID taskId, UUID userId);
}
