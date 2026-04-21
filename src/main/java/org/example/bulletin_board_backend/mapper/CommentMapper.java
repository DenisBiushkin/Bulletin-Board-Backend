package org.example.bulletin_board_backend.mapper;

import org.example.bulletin_board_backend.dto.response.CommentResponse;
import org.example.bulletin_board_backend.entity.CommentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(source = "advertisement.id", target = "advertisementId")
    @Mapping(source = "user.name", target = "authorName")
    // CreatedAt мапится автоматически, так как имена полей совпадают
    CommentResponse toResponse(CommentEntity comment);
}