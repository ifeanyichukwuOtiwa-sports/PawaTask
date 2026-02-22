package iwo.wintech.pawatask.persistence.user;

import aQute.bnd.annotation.plugin.InternalPluginNamespace;
import iwo.wintech.pawatask.entity.PawaUser;
import iwo.wintech.pawatask.persistence.dto.PawaUserDto;

import java.util.Optional;
import java.util.UUID;

public interface PawaUserRepository {
    Optional<PawaUser> findByUsername(String username);
    Optional<PawaUser> findByUserId(UUID userId);
    void save(PawaUser user);
}
