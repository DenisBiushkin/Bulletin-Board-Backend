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
public class SelectConfig extends AttributeConfig {
    private Boolean multiselect;
    private List<Option> options;

    private Integer minItems;
    private Integer maxItems;
}