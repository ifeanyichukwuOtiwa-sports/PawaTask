package iwo.wintech.pawatask.persistence.common;

import lombok.experimental.UtilityClass;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@UtilityClass
public class PersistenceCommons {

    public static final String USER_ID = "x-pawa-authorId";
    public static final String USER_UUID = "x-pawa-userUuid";
    public static final String TOKEN_HEADER = "x-pawa-token";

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
}
