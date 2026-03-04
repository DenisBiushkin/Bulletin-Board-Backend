package org.example.bulletin_board_backend.service;


import jakarta.transaction.Transactional;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.response.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.CategoryAdminDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {
    private AdvertisementCategoryRepository categoryRepository;

    public  CategoryService(AdvertisementCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    @Transactional
    //оборачивается через Aspect Around
    public CategoryAdminDto create(CategoryAdminRequest categoryAdminRequest) {

        //есть ли parent
        Optional<CategoriesEntity> optionalEntity = categoryRepository.findById(categoryAdminRequest.getParentId());
        var categoryEntity = optionalEntity.orElseThrow(
                ()->new IllegalArgumentException("Такого родителя для "+categoryAdminRequest.getCategoryName()+" не существует")
        );

        //нету ли уже такого же категории
        if (!categoryEntity.getName().toLowerCase().equals(categoryAdminRequest.getCategoryName().toLowerCase())) {
            throw new IllegalArgumentException("Такая категория уже существует");
        }

        var path =categoryEntity.getPath();
        var level = categoryEntity.getLevel();
        CategoriesEntity newEntity = CategoriesEntity.builder()
                .name(categoryAdminRequest.getCategoryName())
                //.path()
                .level(level+1)
                .slug(categoryAdminRequest.getSlug())
                .build();
        return  CategoryAdminDto.builder().build();
    }




    private String generatePath(CategoriesEntity category) {
        if (category.getParent() == null) {
            return "." + category.getId() + ".";
        } else {
            return category.getParent().getPath() + category.getId() + ".";
        }
    }

    public CategoryAdminDto getCategoryAdminDtoById(Long id) {
        var categoryEntity = categoryRepository.findById(id).orElseThrow(
                ()-> new RuntimeException("")
        );
        return CategoryAdminDto.builder().name(categoryEntity.getName()).level(categoryEntity.getLevel()).build();
    }

}
