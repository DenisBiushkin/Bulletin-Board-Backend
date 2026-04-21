package org.example.bulletin_board_backend.dto.request.attribute;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryAttributeRequest {
    @NotNull
    private Boolean required;
    @NotNull
    private Boolean filterable;
    @NotNull
    private Boolean editable;
    @Min(1)
    @NotNull
    private Integer sortOrder;
}
