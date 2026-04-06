package org.example.bulletin_board_backend.entity.attribute.response;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeConfig;
import org.example.bulletin_board_backend.entity.attribute.schema.Option;

import java.util.List;

@Data
@NoArgsConstructor
//TODO разделить внутренний и внешний конфиг атрибутов
public class AttributeConfigDto {

    /**
     * Тип атрибута/фильтра.
     * Используется для выбора нужного config-класса.
     */
    private AttributeTypeSchema type;

    @JsonTypeInfo(
            use = JsonTypeInfo.Id.NAME,
            include = JsonTypeInfo.As.EXTERNAL_PROPERTY,
            property = "type"
    )
    @JsonSubTypes({
            @JsonSubTypes.Type(value = TextConfig.class, name = "TEXT"),//текстовое поле
            @JsonSubTypes.Type(value = RangeConfig.class, name = "RANGE"),// от до
            @JsonSubTypes.Type(value = EnumConfig.class, name = "ENUM"),//единичный или множественный выбор
            @JsonSubTypes.Type(value = ReferenceConfig.class, name = "REFERENCE"),
            @JsonSubTypes.Type(value = ReferenceConfig.class, name = "REFERENCE_MULTI"),
    })
    private AttributeConfig config;

    // ---------------------------------------------------------
    // ENUM: типы атрибутов и фильтров
    // ---------------------------------------------------------



    // ---------------------------------------------------------
    // Базовый интерфейс
    // ---------------------------------------------------------

    public interface AttributeConfig {}



    @Data
    @NoArgsConstructor
    public static class TextConfig implements AttributeConfig {
        private Integer maxLength;
        private String placeholder;
    }

    @Data
    @NoArgsConstructor
    public static class RangeConfig implements AttributeConfig {
        private Double min;
        private Double max;
        private Double step;
        private String unit;
    }

    @Data
    @NoArgsConstructor
    public static class EnumConfig implements AttributeConfig {
        private Boolean multiselect;
        private List<Option> options;
    }

    @Data
    @NoArgsConstructor
    public static class ReferenceConfig implements AttributeConfig {
        private Long dictionaryId;
        private boolean hierarchical;
        private Long dependsOn;
    }

}
    