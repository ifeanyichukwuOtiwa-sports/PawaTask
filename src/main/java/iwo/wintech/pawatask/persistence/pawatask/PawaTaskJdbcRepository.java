package iwo.wintech.pawatask.persistence.pawatask;

import iwo.wintech.pawatask.entity.PawaTask;
import iwo.wintech.pawatask.entity.Priority;
import iwo.wintech.pawatask.persistence.common.PawaTaskFilter;
import iwo.wintech.pawatask.persistence.common.PersistenceCommons;
import iwo.wintech.pawatask.persistence.common.SqlQueryBuilder;
import iwo.wintech.pawatask.persistence.dto.PawaTaskUpDateDto;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@RequiredArgsConstructor
@Repository
public class PawaTaskJdbcRepository implements PawaTaskRepository {
    private final JdbcClient jdbcClient;

    @Override
    public void save(final PawaTask task) {
        final String sql = """
                INSERT INTO pawa_task (id, user_id, title, description, due_date, priority, is_public, created_at)
                VALUES (:id, :userId, :title, :description, :dueDate, :priority, :isPublic, :createdAt)
                ON DUPLICATE KEY
                    UPDATE title = :title,
                           description = :description,
                           due_date = :dueDate,
                           priority = :priority,
                           is_public = :isPublic,
                           last_modified = NOW()
                """;

        jdbcClient.sql(sql)
                .param("id", PersistenceCommons.convertUUIDToBytes(task.id()))
                .param("userId", PersistenceCommons.convertUUIDToBytes(task.userId()))
                .param("title", task.title())
                .param("description", task.description())
                .param("dueDate", task.dueDate())
                .param("priority", task.priority().name())
                .param("isPublic", task.isPublic())
                .param("createdAt", task.createdAt())
                .update();
    }

    @Override
    public Optional<PawaTask> findById(final UUID id) {
        final String sql = """
                SELECT *
                FROM pawa_task
                WHERE id = :id
                    AND is_deleted = false
                """;
        return jdbcClient.sql(sql)
                .param("id", PersistenceCommons.convertUUIDToBytes(id))
                .query(mapRowToPawaTask())
                .optional();
    }

    @Override
    public void deleteById(final UUID id) {
        final String sql = """
                UPDATE pawa_task
                SET is_deleted = true
                WHERE id = :id
                """;
        jdbcClient.sql(sql).
                param("id", PersistenceCommons.convertUUIDToBytes(id))
                .update();
    }

    @Override
    public void markAsCompleted(final UUID id, final UUID userId) {
        final String sql = """
                UPDATE pawa_task
                SET completed = true
                WHERE id = :id
                AND user_id = :userId
                """;
        jdbcClient.sql(sql)
                .param("id", PersistenceCommons.convertUUIDToBytes(id))
                .param("userId", PersistenceCommons.convertUUIDToBytes(userId))
                .update();
    }

    @Override
    public Optional<PawaTask> findByUserId(final UUID userId, final UUID taskId) {
        final String sql = """
                SELECT *
                FROM pawa_task
                WHERE user_id = :userId AND id = :taskId
                """;
        return jdbcClient.sql(sql)
                .param("userId", PersistenceCommons.convertUUIDToBytes(userId))
                .param("taskId", PersistenceCommons.convertUUIDToBytes(taskId))
                .query(mapRowToPawaTask())
                .optional();
    }

    @Override
    public List<PawaTask> findAllByUserId(final UUID userId) {
        final String sql = """
                SELECT *
                FROM pawa_task
                WHERE user_id = :userId
                """;
        return jdbcClient.sql(sql)
                .param("userId", PersistenceCommons.convertUUIDToBytes(userId))
                .query(mapRowToPawaTask())
                .list();
    }

    private static @NonNull RowMapper<PawaTask> mapRowToPawaTask() {

        return (rs, rowNum) -> PawaTask.builder()
                .id(PersistenceCommons.convertBytesToUUID(rs.getBytes("id")))
                .userId(PersistenceCommons.convertBytesToUUID(rs.getBytes("user_id")))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .dueDate(rs.getTimestamp("due_date").toLocalDateTime())
                .priority(Priority.valueOf(rs.getString("priority")))
                .isPublic(rs.getBoolean("is_public"))
                .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                .completed(rs.getBoolean("completed"))
                .lastModified(getNullableLocalDateTime(rs.getTimestamp("last_modified")))
                .isDeleted(rs.getBoolean("is_deleted"))
                .build();
    }

    private static LocalDateTime getNullableLocalDateTime(final Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    @Override
    public List<PawaTask> findTasksWithFilters(final PawaTaskFilter f) {
        var query = new SqlQueryBuilder("SELECT * FROM pawa_task", "is_deleted = false");

        query.addCondition("user_id = :authorId", "authorId", PersistenceCommons.convertUUIDToBytes(f.userId()), Function.identity())
                .addCondition("id = :taskId", "taskId", PersistenceCommons.convertUUIDToBytes(f.taskId()), Function.identity())
                .addCondition("priority = :priority", "priority", f.priority(), Enum::name)
                .addCondition("completed = :completed", "completed", f.completed(), Function.identity())
                .addCondition("is_public = :isPublic", "isPublic", f.isPublic(), Function.identity())
                .addCondition("due_date >= :dueFrom", "dueFrom", f.dueFrom(), Function.identity())
                .addCondition("due_date <= :dueTo", "dueTo", f.dueTo(), Function.identity())
                .orderBy("COALESCE(last_modified, created_at) DESC");

        String sql = query.build();
        return jdbcClient.sql(sql)
                .params(query.getParams())
                .query(mapRowToPawaTask())
                .list();
    }

    @Override
    public void updateTask(final UUID id, final PawaTaskUpDateDto dto) {
        final String sql = """
                UPDATE pawa_task
                SET title = :title,
                  description = :description,
                  due_date = :dueDate,
                  priority = :priority,
                  is_public = :isPublic,
                  last_modified = NOW()
                WHERE id = :id
                """;
        jdbcClient.sql(sql)
                .param("title", dto.title())
                .param("description", dto.description())
                .param("dueDate", dto.dueDate())
                .param("priority", dto.priority().name())
                .param("isPublic", dto.isPublic())
                .param("id", PersistenceCommons.convertUUIDToBytes(id))
                .update();
    }
}
