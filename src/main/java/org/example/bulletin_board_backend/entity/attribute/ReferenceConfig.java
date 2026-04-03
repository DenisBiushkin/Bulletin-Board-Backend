package org.example.bulletin_board_backend.entity.attribute;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.enums.DictionaryType;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReferenceConfig extends AttributeConfig {

    private Long rootId; // ID записи-якоря в dictionary_entries
    private DictionaryType targetType; // BRAND, MODEL и т.д.
    private String dependsOn; // Имя другого атрибута, от которого зависим


}
