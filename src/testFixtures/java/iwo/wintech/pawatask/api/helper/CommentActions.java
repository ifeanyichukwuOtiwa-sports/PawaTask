package iwo.wintech.pawatask.api.helper;

import iwo.wintech.pawatask.persistence.dto.CommentDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

public record CommentActions(
        RestClient authenticatedRequest
) {
    public void add(final CommentDto dto) {
        authenticatedRequest()
                .post()
                .uri("/api/v1/tasks/{taskId}/comments", dto.taskId())
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public List<CommentDto> getForTask(final UUID taskId) {
        return authenticatedRequest()
                .get()
                .uri("/api/v1/tasks/{taskId}/comments", taskId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<CommentDto>>() {});
    }
}
