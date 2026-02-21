package iwo.wintech.pawatask.persistence.common;

import lombok.experimental.UtilityClass;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@UtilityClass
public class PersistenceCommons {

    public static byte[] convertUUIDToBytes(final UUID uuid) {
        final ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
        bb.putLong(uuid.getMostSignificantBits());
        bb.putLong(uuid.getLeastSignificantBits());
        return bb.array();
    }

    public static UUID convertBytesToUUID(final byte[] bytes) {
        final ByteBuffer bb = ByteBuffer.wrap(bytes);
        return new UUID(bb.getLong(), bb.getLong());
    }

    private <T> void addCondition(final List<String> clauses, final Map<String, Object> params,
                                  final String condition, final String paramName, final T value,
                                  final Function<T, Object> mapper) {
        if (value != null && (!(value instanceof String s) || !s.isBlank())) {
            clauses.add(condition);
            params.put(paramName, mapper.apply(value));
        }
    }
}
