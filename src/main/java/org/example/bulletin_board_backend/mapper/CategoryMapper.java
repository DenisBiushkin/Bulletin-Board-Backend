package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.response.category.CategoryAdminDto;
import org.example.bulletin_board_backend.dto.response.category.CategoryBreadCrumbDto;
import org.example.bulletin_board_backend.dto.response.category.CategoryResponseDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoryMapper {

    @Mapping(target = "slag", source = "categoryEntity.slug")
   public CategoryResponseDto toResponseDto(CategoriesEntity categoryEntity);
    @Mapping(target = "sortOrder", source = "categoryEntity.level")
    CategoryBreadCrumbDto toBreadCrumbDto(CategoriesEntity categoryEntity);

    CategoryAdminDto toCategoryAdminDto(CategoriesEntity categoryEntity);

    List<CategoryResponseDto> toResponseDtoList(List<CategoriesEntity> entities);
}
