package org.example.bulletin_board_backend.entity.attribute.schema;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.Transient;
import org.example.bulletin_board_backend.entity.attribute.response.AttributeConfigDto;

//Jackson polymorphism

//TODO гг вп дубликаты type внутри config
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        visible = true//будет доступно в Java объекте (как обычное поле)
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TextConfig.class, name = "TEXT"),//текстовое поле
        @JsonSubTypes.Type(value = RangeConfig.class, name = "RANGE"),
        @JsonSubTypes.Type(value = SelectConfig.class, name = "SELECT"),
        @JsonSubTypes.Type(value = ReferenceConfig.class, name = "REFERENCE")
})
public abstract class AttributeConfig {
     //поле type доступно в Java для Jackson, но JPA его не сохраняет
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
