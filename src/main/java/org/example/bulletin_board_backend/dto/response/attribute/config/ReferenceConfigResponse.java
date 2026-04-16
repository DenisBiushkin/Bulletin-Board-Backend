package org.example.bulletin_board_backend.dto.response.attribute.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Конфигурация ссылочных значений(Получаются отдельно по id)")
public class ReferenceConfigResponse extends AttributeConfigResponse {
    @Schema(
            description = "Способ загрузки значений: inline или dictionary",
            example = "inline",
            allowableValues = {"inline", "dictionary"}
    )
    private String load; // "inline" | "dictionary"

    @Schema(description = "ID технической сущности(Целевой класс: Авто,Скутеры,Фены)", example = "100")
    private Long entityTypeId ; // id технической сущности

    @Schema(description = "ID целевого типа(Brand,Model,Subbrand)", example = "200")
    private Long targetTypeId;

    @Schema(
            description = "ID атрибута, от которого зависит выбор (dependency),если зависимости нет null",
            example = "10"
    )
    private Long dependsAttributeOn; // id другого атрибута

    @Schema(
            description = "Список значений (используется только при load = inline)"
    )
    private List<ReferenceValueResponse> values; // если inline
}