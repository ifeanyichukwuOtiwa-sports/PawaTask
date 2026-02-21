package iwo.wintech.pawatask.persistence.pawatask;

import iwo.wintech.pawatask.entity.PawaTask;
import iwo.wintech.pawatask.persistence.common.PawaTaskFilter;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PawaTaskRepository {

    void save(PawaTask task);
    Optional<PawaTask> findById(UUID id);
    void deleteById(UUID id);
    void markAsCompleted(UUID id, final UUID userId);
    Optional<PawaTask> findByUserId(UUID userId, UUID taskId);
    List<PawaTask> findAllByUserId(UUID userId);
    List<PawaTask> findTasksWithFilters(PawaTaskFilter f);
    void updateTask(UUID id, PawaTaskUpDateDto dto);
}
