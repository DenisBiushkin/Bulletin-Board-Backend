package org.example.bulletin_board_backend.dto.response.attribute.config;

import java.util.List;

public class ReferenceConfigResponse extends AttributeConfigResponse {
    private String load; // "inline" | "dictionary"
    private Long entityTypeId ; // id технической сущности

    private Long targetTypeId;
    private Long dependsAttributeOn; // id другого атрибута

    private List<ReferenceValueResponse> values; // если inline
}