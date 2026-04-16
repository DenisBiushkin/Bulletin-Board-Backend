package org.example.bulletin_board_backend.dto.response.attribute.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(
        description = "Базовая конфигурация атрибута",
        discriminatorProperty = "type",
        oneOf = {
                TextConfigResponse.class,
                RangeConfigResponse.class,
                SelectConfigResponse.class,
                ReferenceConfigResponse.class
        }
)
//для Jackson
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = RangeConfigResponse.class, name = "RANGE"),
        @JsonSubTypes.Type(value = SelectConfigResponse.class, name = "SELECT"),
        @JsonSubTypes.Type(value = ReferenceConfigResponse.class, name = "REFERENCE"),
        @JsonSubTypes.Type(value = TextConfigResponse.class, name = "TEXT")
})
public abstract class AttributeConfigResponse {
    @Schema(
            description = "Тип конфигурации",
            example = "REFERENCE",
            allowableValues = {"TEXT", "RANGE", "SELECT", "REFERENCE"}
    )
    private String type;      // TEXT, RANGE, SELECT, REFERENCE

}