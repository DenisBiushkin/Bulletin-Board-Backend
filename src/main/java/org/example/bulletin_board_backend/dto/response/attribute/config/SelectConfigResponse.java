package org.example.bulletin_board_backend.dto.response.attribute.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SelectConfigResponse extends AttributeConfigResponse {
    private Boolean multiselect;
    private List<ReferenceValueResponse> values; // inline values
    private Integer minItems;
    private Integer maxItems;
}