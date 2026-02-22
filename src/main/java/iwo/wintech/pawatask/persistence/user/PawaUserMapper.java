package iwo.wintech.pawatask.persistence.user;

import iwo.wintech.pawatask.entity.PawaUser;
import iwo.wintech.pawatask.persistence.dto.PawaUserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PawaUserMapper {
    @Mapping(target = "userId", source = "id")
    PawaUserDto toDto(PawaUser user);
}
