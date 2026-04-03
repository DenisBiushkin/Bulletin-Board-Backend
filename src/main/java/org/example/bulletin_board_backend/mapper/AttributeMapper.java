package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.request.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeResponseDto;
import org.example.bulletin_board_backend.entity.AttributeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

//Spring Bean-чтобы не забыть
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public abstract class AttributeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "label", source = "label")
    @Mapping(target = "attributeType", source = "type")
    @Mapping(target = "config", source = "config")
    public abstract AttributeEntity toEntity(CreateAttributeRequest request);


    @Mapping(target = "type", source = "attributeType")
    public abstract AttributeResponseDto toResponse(AttributeEntity entity);

    public abstract List<AttributeResponseDto> toResponseList(List<AttributeEntity> entities);
}
