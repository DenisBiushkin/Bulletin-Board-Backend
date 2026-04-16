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
@Schema(description = "Конфигурация текстового атрибута")
public class TextConfigResponse  extends AttributeConfigResponse{

    @Schema(description = "Максимальная длина строки", example = "255")
    private Integer maxLength;
    @Schema(description = "Placeholder для поля ввода", example = "Введите значение")
    private String placeholder;
}
