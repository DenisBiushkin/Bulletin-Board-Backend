package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.response.category.CategoryAdminDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.springframework.stereotype.Component;

@Component
public class CategoryAdminMapper implements Mapper<CategoriesEntity, CategoryAdminDto>{

    @Override
    public CategoryAdminDto toDto(CategoriesEntity data) {
       // var optional = Optional.ofNullable(data.getParent());
        CategoryAdminDto categoryAdminDto = CategoryAdminDto.builder()
                .id(data.getId())
                .name(data.getName())
                .path(data.getPath())
                .slug(data.getSlug())
                .level(data.getLevel())
                .createdAt(data.getCreatedAt())
                .sortOrder(data.getSortOrder())
                .hasChildrens(data.getHasChildren())
                .parentId(null)
                .build();
        return categoryAdminDto;
    }

    @Override
    public CategoriesEntity toEntity(CategoryAdminDto data) {
        return null;
    }
}
