package org.example.bulletin_board_backend.dto.request.attribute;

import lombok.Data;

import java.util.List;



@Data
public class AttributeFilterRequest {

    private Long attributeId; // slug или id

    // для SELECT и REFERENCE (оба через ID)
    private List<Long> dictionaryIds;

    // для числовых диапазонов
    private Double from;
    private Double to;

    // для текстовых значений
    private String text;
}