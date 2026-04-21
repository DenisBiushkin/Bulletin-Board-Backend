package org.example.bulletin_board_backend.entity.attribute.schema;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TextConfig extends AttributeConfig {
        private Integer maxLength;
        private String placeholder;
}