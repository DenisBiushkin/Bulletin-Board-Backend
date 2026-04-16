package org.example.bulletin_board_backend.mapper;

import org.example.bulletin_board_backend.dto.response.attribute.config.*;
import org.example.bulletin_board_backend.entity.attribute.schema.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
//@Mapper(componentModel = "spring")
public interface AttributeConfigMapper {

    // ===== Полиморфный маппинг =====
    @Mapping(target = "type", source = "type")
    @Mapping(target = "slug", source = "name")
    @Mapping(target = "editable", ignore = true)
    @Mapping(target = "filterable", ignore = true)
    AttributeConfigResponse toResponse(AttributeConfig attribute);

    // ===== Конкретные типы =====
    //Они совпадают
    RangeConfigResponse toRangeResponse(RangeConfig config);

    //  ===== Маппинг TextConfig → TextConfigResponse =====
    //Они совпадают
    TextConfigResponse toTextConfig(TextConfig textConfig);

    @Mapping(target = "values", ignore = true)
    SelectConfigResponse toSelectResponse(SelectConfig config);

    @Mapping(target = "load", ignore = true)
    @Mapping(target = "entityTypeId",source = "entityTypeId")
    @Mapping(target = "targetType", source = "targetType")
    @Mapping(target = "dependsAttributeOn", source = "dependsOn")
    @Mapping(target = "values", ignore = true)
    ReferenceConfigResponse toReferenceResponse(ReferenceConfig config);





}