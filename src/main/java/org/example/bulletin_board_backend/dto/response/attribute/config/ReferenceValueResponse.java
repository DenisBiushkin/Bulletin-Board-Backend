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
@Schema(description = "Значение справочника/списка")
public class ReferenceValueResponse {

    @Schema(description = "ID значения в справочнике", example = "1")
    private Long dictionaryId;

    @Schema(description = "Отображаемое значение", example = "Красный")
    private String value;
}