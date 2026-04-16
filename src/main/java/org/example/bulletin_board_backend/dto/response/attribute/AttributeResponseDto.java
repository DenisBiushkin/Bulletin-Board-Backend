package org.example.bulletin_board_backend.dto.response.attribute;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.dto.response.attribute.config.*;
import org.example.bulletin_board_backend.entity.enums.ValueMode;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
//для фильтров и окон создания объявления
@Schema(description = "Атрибут категории")
public class AttributeResponseDto {
    @Schema(description = "ID атрибута", example = "10")
    private Long id;
    @Schema(description = "Системное имя атрибута", example = "car-brands")
    private String name;
    @Schema(description = "Отображаемое имя", example = "Марка")
    private String label;
    @Schema(
            description = "Тип атрибута. Используется как discriminator для config",
            example = "REFERENCE",
            allowableValues = {"TEXT", "RANGE", "SELECT", "REFERENCE"}
    )
    private String type;//
    private ValueMode valueMode; //указать клиенту как отправлять данные
    @Schema(
            description ="""
            Конфигурация атрибута (polymorphic).
            Структура зависит от поля type:
            - TEXT --> TextConfigResponse
            - RANGE --> RangeConfigResponse
            - SELECT --> SelectConfigResponse
            - REFERENCE --> ReferenceConfigResponse
            """,
            oneOf = {
                    TextConfigResponse.class,
                    RangeConfigResponse.class,
                    SelectConfigResponse.class,
                    ReferenceConfigResponse.class
            },
            discriminatorProperty = "type"
    )
    private AttributeConfigResponse config;
}