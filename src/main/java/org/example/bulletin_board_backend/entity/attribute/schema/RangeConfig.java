package org.example.bulletin_board_backend.entity.attribute.schema;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class RangeConfig extends AttributeConfig {
    @Schema(description = "Minimum allowed value")
    private Integer min;
    @Schema(description = "Maximum allowed value")
    private Integer max;
    private String unit;
}