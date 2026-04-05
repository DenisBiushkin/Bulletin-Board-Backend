package org.example.bulletin_board_backend.entity.attribute.schema;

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
@Schema(
        name = "SELECT",
        description = "Number attribute configuration"
)
public class SelectConfig extends AttributeConfig {
    @Schema(description = "List of available options", example = "[\"Option 1\", \"Option 2\", \"Option 3\"]")
    private List<Option> options;
}