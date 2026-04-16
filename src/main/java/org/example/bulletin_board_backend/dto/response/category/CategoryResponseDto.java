package org.example.bulletin_board_backend.dto.response.category;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryResponseDto {

    private Long id;
    private String name;
    private String slag;
    private Integer level;
    private Boolean hasChildren;
    private Boolean isLeaf;

}
