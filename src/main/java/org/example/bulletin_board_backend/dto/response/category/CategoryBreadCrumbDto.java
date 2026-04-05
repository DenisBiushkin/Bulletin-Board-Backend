package org.example.bulletin_board_backend.dto.response.category;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryBreadCrumbDto {

    private Long id;
    private String name;
    private String slug;
    private Long sortOrder;
}
