package org.example.bulletin_board_backend.entity.attribute;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.example.bulletin_board_backend.entity.enums.AttributeType;

//Jackson polymorphism
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NumberConfig.class, name = "NUMBER"),
        @JsonSubTypes.Type(value = SelectConfig.class, name = "SELECT")
})
public abstract class AttributeConfig {

}
