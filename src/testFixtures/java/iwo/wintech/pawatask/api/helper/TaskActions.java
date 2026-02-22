package iwo.wintech.pawatask.api.helper;

import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

public record TaskActions(
        RestClient authenticatedRequest
) {
    public PawaTaskDto create(final PawaTaskDto dto) {
        return authenticatedRequest()
                .post()
                .uri("/api/v1/tasks")
                .body(dto)
                .retrieve()
                .body(PawaTaskDto.class);
    }

    public PawaTaskDto get(final UUID id) {
        return authenticatedRequest()
                .get()
                .uri("/api/v1/tasks/{id}", id)
                .retrieve()
                .body(PawaTaskDto.class);
    }

    public List<PawaTaskDto> findAll() {
        return authenticatedRequest()
                .get()
                .uri("/api/v1/tasks/user")
                .retrieve()
                .body(new ParameterizedTypeReference<List<PawaTaskDto>>() {});
    }

    public void update(final UUID id, final PawaTaskUpDateDto dto) {
        authenticatedRequest()
                .put()
                .uri("/api/v1/tasks/{id}", id)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void delete(final UUID id) {
        authenticatedRequest()
                .delete()
                .uri("/api/v1/tasks/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }

    public void markAsCompleted(final UUID id) {
        authenticatedRequest()
                .patch()
                .uri("/api/v1/tasks/{id}/complete", id)
                .retrieve()
                .toBodilessEntity();
    }

}
