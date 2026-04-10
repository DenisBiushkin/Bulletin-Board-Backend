package org.example.bulletin_board_backend.dto.response.attribute.config;

import java.util.List;

public class SelectConfigResponse extends AttributeConfigResponse {
    private Boolean multiselect;
    private List<OptionResponse> values; // inline values
    private Integer minItems;
    private Integer maxItems;
}