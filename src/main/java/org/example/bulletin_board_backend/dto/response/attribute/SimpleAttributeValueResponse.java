package org.example.bulletin_board_backend.dto.response.attribute;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SimpleAttributeValueResponse {
    private String name;
    private String value;
}
