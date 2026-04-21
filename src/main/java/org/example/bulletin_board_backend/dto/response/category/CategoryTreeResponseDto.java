package org.example.bulletin_board_backend.dto.response.category;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryTreeResponseDto {

    private Long id;
    private String name;
    private Long parent_id;
    private Integer level;
    @Builder.Default
    private List<CategoryTreeResponseDto> children =  new ArrayList<>();
}
