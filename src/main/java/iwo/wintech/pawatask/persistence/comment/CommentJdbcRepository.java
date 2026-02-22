package iwo.wintech.pawatask.persistence.comment;

import iwo.wintech.pawatask.entity.Comment;
import iwo.wintech.pawatask.persistence.common.PersistenceCommons;
import iwo.wintech.pawatask.persistence.dto.CommentDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Repository
public class CommentJdbcRepository implements CommentRepository {
    private static final RowMapper<Comment> commentRowMapper = (rs, rowNum) -> Comment.builder()
            .id(PersistenceCommons.convertBytesToUUID(rs.getBytes("id")))
            .taskId(PersistenceCommons.convertBytesToUUID(rs.getBytes("task_id")))
            .content(rs.getString("content"))
            .authorId(PersistenceCommons.convertBytesToUUID(rs.getBytes("author_id")))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .isHidden(rs.getBoolean("is_hidden"))
            .build();

    private final JdbcClient jdbcClient;

    @Override
    public void save(final Comment comment) {
        final String sql = """
                INSERT INTO comment (id, task_id, content, author_id, created_at, is_hidden)
                VALUES (:id, :taskId, :content, :authorId, :createdAt, :isHidden)
                """;
        jdbcClient.sql(sql)
                .param("id", PersistenceCommons.convertUUIDToBytes(comment.id()))
                .param("taskId", PersistenceCommons.convertUUIDToBytes(comment.taskId()))
                .param("content", comment.content())
                .param("authorId", PersistenceCommons.convertUUIDToBytes(comment.authorId()))
                .param("createdAt", comment.createdAt())
                .param("isHidden", comment.isHidden())
                .update();
    }

    @Override
    public Optional<Comment> findById(final UUID id) {
        final String sql = """
                SELECT id, task_id, content, author_id, created_at, is_hidden
                FROM comment
                WHERE id = :id
                """;
        return jdbcClient.sql(sql)
                .param("id", PersistenceCommons.convertUUIDToBytes(id))
                .query(commentRowMapper)
                .optional();
    }

    @Override
    public List<Comment> findAllByTaskId(final UUID taskId, final boolean includeHidden) {
        final String sql = """
                SELECT id, task_id, content, author_id, created_at, is_hidden
                FROM comment
                WHERE task_id = :taskId
                    AND (is_hidden = false OR :includeHidden)
                """;
        return jdbcClient.sql(sql)
                .param("taskId", PersistenceCommons.convertUUIDToBytes(taskId))
                .param("includeHidden", includeHidden)
                .query(commentRowMapper).list();
    }

    @Override
    public void updateHiddenStatus(final UUID commentId, final boolean isHidden) {
        final String sql = """
                UPDATE comment
                SET is_hidden = :isHidden
                WHERE id = :commentId
                """;
        jdbcClient.sql(sql)
                .param("commentId", PersistenceCommons.convertUUIDToBytes(commentId))
                .param("isHidden", isHidden)
                .update();
    }
}
