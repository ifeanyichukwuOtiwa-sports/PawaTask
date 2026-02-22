package iwo.wintech.pawatask.persistence.config;

import iwo.wintech.pawatask.persistence.common.PersistenceCommons;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;

import java.util.List;
import java.util.UUID;

@Configuration
public class PawaTaskPersistenceConfig extends AbstractJdbcConfiguration {

    @Override
    public JdbcCustomConversions jdbcCustomConversions() {
        return new JdbcCustomConversions(List.of(
                new UUIDToByteArrayConverter(),
                new ByteArrayToUUIDConverter()
        ));
    }

    @WritingConverter
    public static class UUIDToByteArrayConverter implements Converter<UUID, byte[]> {
        @Override
        public byte[] convert(final UUID source) {
            return PersistenceCommons.convertUUIDToBytes(source);
        }
    }

    @ReadingConverter
    public static class ByteArrayToUUIDConverter implements Converter<byte[], UUID> {
        @Override
        public UUID convert(byte[] source) {
            return PersistenceCommons.convertBytesToUUID(source);
        }
    }
}
