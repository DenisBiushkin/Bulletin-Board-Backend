package org.example.bulletin_board_backend.dto.response.attribute.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RangeConfigResponse extends AttributeConfigResponse {
    private Integer min;
    private Integer max;
    private String unit;
}