package iwo.wintech.pawatask.starter;

import iwo.wintech.pawatask.api.PawaTaskRestClient;
import iwo.wintech.pawatask.entity.Priority;
import iwo.wintech.pawatask.persistence.dto.CommentDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;
import iwo.wintech.pawatask.rest.auth.RegisterDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatExceptionOfType;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@Slf4j
@Import(value = {TestcontainersConfiguration.class, PawaTaskApplication.class})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PawaTaskApplicationTests {
    @Autowired
    private PawaTaskRestClient client;

    @Test
    void contextLoads() {
    }

    @Test
    void verifySanityTests() {
        final RegisterDto newUser = new RegisterDto("testFirstName", "testLastName", "testUserName", "testPassword");

        try (final var session = client.register(newUser).startSession("testUserName", "testPassword")) {
            final PawaTaskDto taskDto = PawaTaskDto.builder()
                    .userId(UUID.fromString(session.userId()))
                    .title("Sanity Check Task")
                    .description("Verify that the end-to-end flow works")
                    .priority(Priority.HIGH)
                    .dueDate(LocalDateTime.now().plusDays(1))
                    .build();

            final PawaTaskDto createdTask = session.client().tasks().create(taskDto);

            assertThat(createdTask.id()).describedAs("Task ID should be generated").isNotNull();
            assertThat(taskDto.title()).isEqualTo(createdTask.title());
            assertThat(taskDto.description()).isEqualTo(createdTask.description());
            assertThat(taskDto.priority()).isEqualTo(createdTask.priority());
            assertThat(taskDto.dueDate()).isEqualTo(createdTask.dueDate());

            final PawaTaskDto retrievedTask = session.client().tasks().get(createdTask.id());
            log.info("Retrieved task {}", retrievedTask);
            log.info("created task {}", createdTask);
            assertThat(retrievedTask).isNotNull();
            assertThat(retrievedTask.id()).isEqualTo(createdTask.id());
            assertThat(retrievedTask.title()).isEqualTo("Sanity Check Task");

            final PawaTaskUpDateDto update = PawaTaskUpDateDto.builder()
                    .title("Sanity Check Task Update")
                    .description("Verify that the end-to-end flow works Update")
                    .dueDate(LocalDateTime.now().plusDays(2))
                    .isPublic(true)
                    .priority(Priority.CRITICAL)
                    .build();

            session.client().tasks().update(createdTask.id(), update);

            final PawaTaskDto updatedTask = session.client().tasks().get(createdTask.id());

            assertThat(updatedTask.title()).isEqualTo("Sanity Check Task Update");
            assertThat(updatedTask.description()).isEqualTo("Verify that the end-to-end flow works Update");

            session.client().tasks().markAsCompleted(createdTask.id());

            final PawaTaskDto completedTask = session.client().tasks().get(createdTask.id());

            assertThat(completedTask.completed()).isTrue();

            // add comment
            final UUID authorId = UUID.randomUUID();
            final CommentDto comment = CommentDto.builder()
                    .taskId(createdTask.id())
                    .content("Sanity check comment")
                    .authorId(authorId)
                    .build();
            session.client().comments().add(comment);
            final List<CommentDto> comments = session.client().comments().getForTask(createdTask.id());
            assertThat(comments).hasSize(1);
            assertThat(comments.getFirst().content()).isEqualTo("Sanity check comment");
            assertThat(comments.getFirst().authorId()).isEqualTo(UUID.fromString(session.userId()));
            assertThat(comments.getFirst().taskId()).isEqualTo(createdTask.id());

            session.client().tasks().delete(createdTask.id());

            assertThatExceptionOfType(HttpClientErrorException.Forbidden.class)
                    .isThrownBy(() -> session.client().tasks().get(createdTask.id()));
        }

        assertThatExceptionOfType(HttpClientErrorException.Forbidden.class)
                .isThrownBy(() -> client.tasks().findAll());
    }

    @Test
    void verifyUserCannotAccessAnotherUsersTask() {
        final RegisterDto owner = new RegisterDto("ownerFirstName", "ownerLastName", "ownerUserName", "testPassword");
        final RegisterDto outsider = new RegisterDto("outsiderFirstName", "outsiderLastName", "outsiderUserName", "testPassword");

        final UUID taskId;
        try (final var ownerSession = client.register(owner).startSession("ownerUserName", "testPassword")) {
            taskId = ownerSession.client().tasks().create(PawaTaskDto.builder()
                    .title("Private Task")
                    .description("Only the owner should access this task")
                    .priority(Priority.MEDIUM)
                    .dueDate(LocalDateTime.now().plusDays(1))
                    .build()).id();
        }

        client.register(outsider);
        try (final var outsiderSession = client.startSession("outsiderUserName", "testPassword")) {
            assertThatExceptionOfType(HttpClientErrorException.Forbidden.class)
                    .isThrownBy(() -> outsiderSession.client().tasks().get(taskId));
            assertThatExceptionOfType(HttpClientErrorException.Forbidden.class)
                    .isThrownBy(() -> outsiderSession.client().comments().getForTask(taskId));
        }
    }

}
