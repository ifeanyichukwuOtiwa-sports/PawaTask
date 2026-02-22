package iwo.wintech.pawatask.api;

import iwo.wintech.pawatask.api.helper.CommentActions;
import iwo.wintech.pawatask.api.helper.TaskActions;
import iwo.wintech.pawatask.rest.auth.LoginResponse;
import iwo.wintech.pawatask.rest.auth.RegisterDto;
import iwo.wintech.pawatask.service.dto.LoginDto;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static iwo.wintech.pawatask.persistence.common.PersistenceCommons.TOKEN_HEADER;
import static iwo.wintech.pawatask.persistence.common.PersistenceCommons.USER_ID;

public class PawaTaskRestClient {
    private final RestClient restClient;
    private String token;
    private String userId;

    public PawaTaskRestClient(final String baseUrl, final RestClient.Builder rcBuilder) {
        this.restClient = rcBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    // --- Authentication ---

    public PawaTaskRestClient login(final String username, final String password) {
        final LoginResponse response = restClient.post()
                .uri("/auth/login")
                .body(new LoginDto(username, password))
                .retrieve()
                .body(LoginResponse.class);

        if (response != null) {
            this.token = response.token();
            this.userId = response.userId();
        }
        return this;
    }

    public PawaTaskTestSession startSession(final String username, final String password) {
        return new PawaTaskTestSession(this.login(username, password), this.userId);
    }

    public PawaTaskRestClient register(final RegisterDto registerDto) {
        restClient.post()
                .uri("/auth/register")
                .body(registerDto)
                .retrieve()
                .toBodilessEntity();
        return this;
    }

    public void logout() {
        if (token != null) {
            authenticatedRequest()
                    .post()
                    .uri("/auth/logout")
                    .retrieve()
                    .toBodilessEntity();
        }
        this.token = null;
        this.userId = null;
    }

    // --- Fluent Actions ---

    public TaskActions tasks() {
        return new TaskActions(authenticatedRequest());
    }

    public CommentActions comments() {
        return new CommentActions(authenticatedRequest());
    }

    // --- Internal Helpers ---

    private RestClient authenticatedRequest() {
        return restClient.mutate()
                .defaultHeader(TOKEN_HEADER, token)
                .defaultHeader(USER_ID, userId)
                .build();
    }
}
