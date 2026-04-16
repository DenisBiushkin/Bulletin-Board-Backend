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
@Schema(description = "Конфигурация выбора из списка")
public class SelectConfigResponse extends AttributeConfigResponse {

    @Schema(description = "Можно выбрать несколько значений", example = "true")
    private Boolean multiselect;

    @Schema(description = "Список доступных значений (inline-подгружаются сразу)")
    private List<ReferenceValueResponse> values; // inline values

    @Schema(description = "Минимальное количество выбранных элементов", example = "1")
    private Integer minItems;

    @Schema(description = "Максимальное количество выбранных элементов", example = "5")
    private Integer maxItems;
}