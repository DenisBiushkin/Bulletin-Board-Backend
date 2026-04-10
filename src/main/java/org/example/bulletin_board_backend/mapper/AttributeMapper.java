package org.example.bulletin_board_backend.mapper;


import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.attribute.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeResponseDto;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeSchemaResponseDto;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeValueResponse;
import org.example.bulletin_board_backend.dto.response.attribute.SimpleAttributeValueResponse;
import org.example.bulletin_board_backend.entity.AttributeSchemaEntity;
import org.example.bulletin_board_backend.service.AttributeSchemaMapperService;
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
    public abstract AttributeSchemaEntity toEntity(CreateAttributeRequest request);


    @Mapping(target = "type", source = "attributeType")
    public abstract AttributeSchemaResponseDto toSchemaResponse(AttributeSchemaEntity entity);

    @Mapping(source = "label", target = "name")
    @Mapping(source = "labelValue", target = "value")
    @Mapping(target = "attributeValueId",source = "attributeId")
    @Mapping(target = "attributeSchemaId",source = "attributeId")
    @Mapping(target = "slug",source = "slag")
    public abstract SimpleAttributeValueResponse toSimpleResponse(AttributeValueResponse response);

    public abstract List<AttributeSchemaResponseDto> toResponseList(List<AttributeSchemaEntity> entities);




}
