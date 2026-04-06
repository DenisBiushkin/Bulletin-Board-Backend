package org.example.bulletin_board_backend.entity.attribute.schema;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.enums.DictionaryType;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReferenceConfig extends AttributeConfig {
    private Long entityTypeId; // ID записи-якоря в dictionary_entries
    private DictionaryType targetType; // BRAND, MODEL и т.д.
    private Long dependsOn; // Имя другого атрибута, от которого зависим
}
