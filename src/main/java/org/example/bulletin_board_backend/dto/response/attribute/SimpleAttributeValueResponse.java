package org.example.bulletin_board_backend.dto.response.attribute;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
//В объявлениях: Карточка в ленте и подробнее
public class SimpleAttributeValueResponse {
    private Long attributeValueId;// Id для конкретного объявления
    private Long attributeSchemaId;// Id в фильтрах или схеме
    private String slug;// для поиска
    private String name;
    private String value;
}
