package iwo.wintech.pawatask.starter;

import iwo.wintech.pawatask.api.PawaTaskRestClient;
import iwo.wintech.pawatask.entity.Priority;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import iwo.wintech.pawatask.rest.auth.RegisterDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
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

            session.client().tasks().delete(createdTask.id());

            assertThatExceptionOfType(HttpClientErrorException.Forbidden.class)
                    .isThrownBy(() -> session.client().tasks().get(createdTask.id()));
        }

        assertThatExceptionOfType(HttpClientErrorException.Forbidden.class)
                .isThrownBy(() -> client.tasks().findAll());
    }

}
