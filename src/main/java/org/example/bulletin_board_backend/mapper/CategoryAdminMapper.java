package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.response.CategoryAdminDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.springframework.stereotype.Component;

@Component
public class CategoryAdminMapper implements Mapper<CategoriesEntity, CategoryAdminDto>{

    @Override
    public CategoryAdminDto toDto(CategoriesEntity data) {
        CategoryAdminDto categoryAdminDto = CategoryAdminDto.builder()
                .id(data.getId())
                .name(data.getName())
                .slug(data.getSlug())
                .createdAt(data.getCreatedAt())
                .sortOrder(data.getSortOrder())
                .parentId(data.getChildren().getFirst().getId())
                .build();
        return null;
    }

    @Override
    public CategoriesEntity toEntity(CategoryAdminDto data) {
        return null;
    }
}
