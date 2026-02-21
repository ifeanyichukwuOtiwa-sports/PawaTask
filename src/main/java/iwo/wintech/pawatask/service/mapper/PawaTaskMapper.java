package iwo.wintech.pawatask.service.mapper;

import iwo.wintech.pawatask.entity.Comment;
import iwo.wintech.pawatask.entity.PawaTask;
import iwo.wintech.pawatask.persistence.dto.CommentDto;
import iwo.wintech.pawatask.persistence.dto.PawaTaskDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PawaTaskMapper {


    // Standard Entity to DTO
    PawaTaskDto toDto(PawaTask entity);

    // Standard DTO to Entity
    @Mapping(target = "lastModified", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "completed", ignore = true)
    @Mapping(target = "isDeleted", constant = "false")
    PawaTask toEntity(PawaTaskDto dto);

    // Comment mapping
    @Mapping(source = "authorId", target = "authorId")
    CommentDto toDto(Comment comment);


    @Mapping(target = "isHidden", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(source = "authorId", target = "authorId")
    Comment toEntity(CommentDto dto);
}
