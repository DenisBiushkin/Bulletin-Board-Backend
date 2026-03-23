package org.example.bulletin_board_backend.entity.attribute;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class NumberConfig extends AttributeConfig {
    private Integer min;
    private Integer max;
    private String unit;
}