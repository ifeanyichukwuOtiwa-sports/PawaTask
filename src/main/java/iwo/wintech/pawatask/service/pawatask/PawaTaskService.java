package iwo.wintech.pawatask.service.pawatask;

import iwo.wintech.pawatask.entity.PawaTask;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PawaTaskService {
    PawaTaskDto createTask(PawaTaskDto dto, UUID userId);
    PawaTaskDto getTask(UUID id);
    List<PawaTaskDto> findAllTasks(UUID userId);
    void updateTask(UUID id, PawaTaskUpDateDto dto);
    void deleteTask(UUID id);
    void markAsCompleted(UUID id, UUID userId);
    Optional<PawaTask> findTaskByUserAndTaskId(UUID userId, UUID taskId);
}
