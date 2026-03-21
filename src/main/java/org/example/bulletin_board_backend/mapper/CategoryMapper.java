package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.response.CategoryAdminDto;
import org.example.bulletin_board_backend.dto.response.CategoryBreadCrumbDto;
import org.example.bulletin_board_backend.dto.response.CategoryResponseDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.factory.Mappers;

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
