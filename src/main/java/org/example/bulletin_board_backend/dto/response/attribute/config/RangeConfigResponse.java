package org.example.bulletin_board_backend.dto.response.attribute.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Конфигурация числового диапазона")
public class RangeConfigResponse extends AttributeConfigResponse {

    @Schema(description = "Минимальное значение", example = "0")
    private Integer min;

    @Schema(description = "Максимальное значение", example = "100")
    private Integer max;

    @Schema(description = "Единица измерения", example = "kg")
    private String unit;
}