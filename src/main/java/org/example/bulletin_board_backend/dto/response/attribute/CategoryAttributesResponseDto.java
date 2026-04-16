package org.example.bulletin_board_backend.dto.response.attribute;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
////ЭТО СХЕМА
//// только ссылки на значения, что откуда брать
@Schema(description = "Ответ с атрибутами категории")
public class CategoryAttributesResponseDto {

    @Schema(description = "ID категории", example = "1001")
    private Long categoryId;

    @Schema(description = "ID типа сущности", example = "2001")
    private Long entityTypeId;

    @ArraySchema(
            schema = @Schema(
                    description = "Список атрибутов категории",
                    implementation = AttributeResponseDto.class
            )
    )
    private List<AttributeResponseDto> attributes;
}
