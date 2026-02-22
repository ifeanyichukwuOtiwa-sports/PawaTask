package iwo.wintech.pawatask.service.auth;

import iwo.wintech.pawatask.persistence.dto.PawaUserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Component
public class SessionService {
    private static final String SESSION_KEY = "pawa.task.user:session:";
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    @Value( "${pawa.task.session.duration:PT30M}")
    private Duration sessionDuration;

    public String createSession(final PawaUserDto user) {
        final String token = UUID.randomUUID().toString();
        final String key = SESSION_KEY + token;
        redisTemplate.opsForValue()
                .set(key, objectMapper.writeValueAsString(user), sessionDuration);
        return token;
    }

    public Optional<PawaUserDto> getUserFromSession(final String token) {
        final String key = SESSION_KEY + token;
        final String json = redisTemplate.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        final PawaUserDto user = objectMapper.readValue(json, PawaUserDto.class);
        return Optional.of(user);
    }

    public void invalidateSession(final String token) {
        final String key = SESSION_KEY + token;
        redisTemplate.delete(key);
    }
}
