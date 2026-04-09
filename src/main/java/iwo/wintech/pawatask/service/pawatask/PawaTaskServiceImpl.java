package iwo.wintech.pawatask.service.pawatask;

import iwo.wintech.pawatask.entity.PawaTask;
import iwo.wintech.pawatask.exception.ResourceNotFoundException;
import iwo.wintech.pawatask.persistence.common.PawaTaskFilter;
import iwo.wintech.pawatask.persistence.pawatask.PawaTaskRepository;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;
import iwo.wintech.pawatask.service.mapper.PawaTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@RequiredArgsConstructor
@Slf4j
@Service
public class PawaTaskServiceImpl implements PawaTaskService {
    private final Supplier<UUID> uuidSupplier;
    private final PawaTaskRepository pawaTaskRepository;
    private final PawaTaskMapper mapper;


    @Override
    public PawaTaskDto createTask(final PawaTaskDto dto, final UUID userId) {
        log.info("Creating task {}, for user {}", userId, dto);
        final PawaTaskDto newTaskWithId = dto.withId(uuidSupplier.get()).withUserId(userId);
        final PawaTask entity = mapper.toEntity(newTaskWithId).withCreatedAt(LocalDateTime.now());
        log.info("Created task {}", entity);
        pawaTaskRepository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public PawaTaskDto getTask(final UUID id) {
        return pawaTaskRepository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    @Override
    public List<PawaTaskDto> findAllTasks(final UUID userId) {
        final PawaTaskFilter filter = PawaTaskFilter.builder()
                .userId(userId)
                .build();

        return pawaTaskRepository.findTasksWithFilters(filter)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public void updateTask(final UUID id, final PawaTaskUpDateDto dto) {
        pawaTaskRepository.updateTask(id, dto);
    }

    @Override
    public void deleteTask(final UUID id) {
        pawaTaskRepository.deleteById(id);
    }

    @Override
    public void markAsCompleted(final UUID id, final UUID userId) {
        pawaTaskRepository.markAsCompleted(id, userId);
    }

    @Override
    public Optional<PawaTask> findTaskByUserAndTaskId(final UUID userId, final UUID taskId) {
        final PawaTaskFilter filter = PawaTaskFilter.builder()
                .userId(userId)
                .taskId(taskId)
                .build();
        return pawaTaskRepository.findTasksWithFilters(filter)
                .stream()
                .findFirst();
    }
}
