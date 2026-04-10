package org.example.bulletin_board_backend.dto.response.attribute;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
////ЭТО СХЕМА
//// только ссылки на значения, что откуда брать
public class CategoryAttributesResponseDto {
    private Long categoryId;
    private Long entityTypeId;
    private List<AttributeResponseDto> attributes;
}
