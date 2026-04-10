package org.example.bulletin_board_backend.dto.request.attribute;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeConfig;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateAttributeRequest {
    @NotBlank
    String name;

    @NotBlank
    String label;

    @NotBlank
    String type;

    @NotNull
    AttributeConfig config;
}
