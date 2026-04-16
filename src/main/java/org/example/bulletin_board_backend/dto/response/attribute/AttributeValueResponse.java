package org.example.bulletin_board_backend.dto.response.attribute;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AttributeValueResponse {
    private Long attributeId;
    private String name;
    private String slag;
    private String label;
    private String labelValue;
    private Long sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    //  private AttributeValueType type;
  //  private AttributeValueConfig value;//polymorphic object для контракта чтобы данные были читабельны
    //и не было фигни типа {attributeId:1 ,value:1} {attributeId:2 ,value:"BMW"}
}
