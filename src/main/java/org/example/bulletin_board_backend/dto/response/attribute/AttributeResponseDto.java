package org.example.bulletin_board_backend.dto.response.attribute;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.dto.response.attribute.config.AttributeConfigResponse;
import org.example.bulletin_board_backend.entity.enums.ValueMode;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
//для фильтров и окон создания объявления
public class AttributeResponseDto {
    private Long id;
    private String name;
    private String label;
    private String type;//
    private ValueMode valueMode; //указать клиенту как отправлять данные
    private AttributeConfigResponse config;
}