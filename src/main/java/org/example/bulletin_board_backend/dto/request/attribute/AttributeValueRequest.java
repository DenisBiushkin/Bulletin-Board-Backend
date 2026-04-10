package org.example.bulletin_board_backend.dto.request.attribute;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//плоская модель


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
/**  Что будем записывать в Advertisement
 * RequestAttributeValue
 *  attributeId: 3
 *  usingValuesIds true/false указывает на использование reference и их Id
 *  valueIds: [1,2,3]
 *  values:["","",""]
 * **/
public class AttributeValueRequest {
    @NotNull
    private Long attributeId;
    @NotNull
    //TODO заменить на ValueMode включая логику
    private Boolean usingValueId;
    private Long valueId;
    private String value;
}
