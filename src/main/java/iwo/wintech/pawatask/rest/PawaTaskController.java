package iwo.wintech.pawatask.rest;

import iwo.wintech.pawatask.persistence.dto.CommentDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;
import iwo.wintech.pawatask.service.business.PawaTaskUseCases;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping(value = "/api/v1/tasks")
public class PawaTaskController {
    private final PawaTaskUseCases service;

    @PostMapping
    public PawaTaskDto createTask(@RequestBody final PawaTaskDto dto, final UUID userId) {
        return service.createTask(dto, userId);
    }

    @GetMapping("/{id}")
    public PawaTaskDto getTask(@PathVariable final UUID id, final UUID userId) {
        return service.getTask(id, userId);
    }

    @GetMapping("/user")
    public List<PawaTaskDto> findAllTasks(final UUID userId) {
        return service.findAllTasks(userId, userId);
    }

    @PutMapping("/{id}")
    public void updateTask(@PathVariable final UUID id, @RequestBody final PawaTaskUpDateDto dto, final UUID userId) {
        service.updateTask(id, dto, userId);
    }

    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable UUID id, final UUID userId) {
        service.deleteTask(id, userId);
    }

    @PatchMapping("/{id}/complete")
    public void markAsCompleted(@PathVariable final UUID id, UUID userId) {
        service.markAsCompleted(id, userId);
    }

    @PostMapping("/{taskId}/comments")
    public void addComment(@PathVariable final UUID taskId, @RequestBody final CommentDto dto, final UUID userId) {
        service.addComment(dto.withTaskId(taskId).withAuthorId(userId), userId);
    }

    @GetMapping("/{taskId}/comments")
    public List<CommentDto> getCommentsForTask(@PathVariable final UUID taskId, final UUID userId) {
        return service.getCommentsForTask(taskId, userId);
    }
}
