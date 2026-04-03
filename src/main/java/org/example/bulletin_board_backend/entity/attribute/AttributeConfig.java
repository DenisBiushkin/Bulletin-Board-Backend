package org.example.bulletin_board_backend.entity.attribute;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.enums.AttributeType;

//Jackson polymorphism
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        visible = true//будет доступно в Java объекте (как обычное поле)
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NumberConfig.class, name = "NUMBER"),
        @JsonSubTypes.Type(value = SelectConfig.class, name = "SELECT"),
        @JsonSubTypes.Type(value = ReferenceConfig.class, name = "REFERENCE")
})
//СВАГА(Swagger)
@Schema(
        description = "Base configuration for attribute",
        discriminatorProperty = "type",
        discriminatorMapping = {
                @DiscriminatorMapping(value = "NUMBER", schema = NumberConfig.class),
                @DiscriminatorMapping(value = "SELECT", schema = SelectConfig.class),
                @DiscriminatorMapping(value = "REFERENCE", schema = ReferenceConfig.class),
        },
        oneOf = {NumberConfig.class, SelectConfig.class,ReferenceConfig.class}
)
public abstract class AttributeConfig {
    // поле type доступно в Java для Jackson, но JPA его не сохраняет
    @Transient
    protected String type;

    protected AttributeConfig() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
