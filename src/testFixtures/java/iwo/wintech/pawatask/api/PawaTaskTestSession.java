package iwo.wintech.pawatask.api;

/**
 * A wrapper for {@link PawaTaskRestClient} that implements {@link AutoCloseable}.
 * When closed, it automatically logs out the associated client.
 * <p>
 * Usage:
 * <pre>{@code
 * try (var session = client.startSession("user", "pass")) {
 *     session.client().tasks().create(...);
 * }
 * }</pre>
 */
public record PawaTaskTestSession(PawaTaskRestClient client, String userId) implements AutoCloseable {

    @Override
    public void close() {
        client.logout();
    }
}
