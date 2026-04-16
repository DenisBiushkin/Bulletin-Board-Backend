package org.example.bulletin_board_backend.dto.response.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryAdminDto {

    private Long id;
    private Long parentId;
    private Integer level;
    private String name;
    private String slug;
    private String path;
    private Integer sortOrder;
    private Boolean active;
    private Boolean isLeaf;
    private Boolean hasChildrens;
    private LocalDateTime createdAt;

}
