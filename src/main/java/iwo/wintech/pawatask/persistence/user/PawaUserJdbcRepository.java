package iwo.wintech.pawatask.persistence.user;

import iwo.wintech.pawatask.entity.PawaUser;
import iwo.wintech.pawatask.persistence.common.PersistenceCommons;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Repository
public class PawaUserJdbcRepository implements PawaUserRepository {
    private final JdbcClient jdbcClient;

    @Override
    public Optional<PawaUser> findByUsername(final String username) {
        return jdbcClient.sql("SELECT * FROM pawa_user WHERE username = :username")
                .param("username", username)
                .query(PawaUser.class).optional();
    }

    @Override
    public Optional<PawaUser> findByUserId(final UUID userId) {
        return jdbcClient.sql("SELECT * FROM pawa_user WHERE id = :id")
                .param("id", PersistenceCommons.convertUUIDToBytes(userId))
                .query(PawaUser.class).optional();
    }

    @Override
    public void save(final PawaUser user) {
        jdbcClient.sql("INSERT INTO pawa_user (id, first_name, last_name, username, password) VALUES (:id, :firstName, :lastName, :username, :password)")
                .param("id", PersistenceCommons.convertUUIDToBytes(user.id()))
                .param("firstName", user.firstName())
                .param("lastName", user.lastName())
                .param("username", user.username())
                .param("password", user.password())
                .update();
    }
}
