package iwo.wintech.pawatask.persistence.common;

import lombok.experimental.UtilityClass;

import java.nio.ByteBuffer;
import java.util.UUID;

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
        long firstLong = bb.getLong();
        long secondLong = bb.getLong();
        return new UUID(firstLong, secondLong);
    }
}
