package org.example.bulletin_board_backend.entity.attribute.schema;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReferenceConfig extends AttributeConfig {
    private Long entityTypeId; // ID записи-якоря в dictionary_entries
    private Long targetTypeId; // BRAND, MODEL и т.д.
    private Long dependsOn; // Имя другого атрибута, от которого зависим
}
