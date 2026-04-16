package org.example.bulletin_board_backend.dto.response.attribute;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.dto.response.attribute.config.AttributeConfigResponse;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeConfig;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class AttributeFilterResponse {

    private Long id;
    private String slug;      // slug
    private Boolean editable; // можно ли заполнять в объявлении
    private Boolean filterable; // можно ли использовать в фильтрах
    private AttributeType type;  // тип интерпретации JSON
    private AttributeConfigResponse config;
}
