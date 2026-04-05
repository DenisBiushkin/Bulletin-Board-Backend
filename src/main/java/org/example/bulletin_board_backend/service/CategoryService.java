package org.example.bulletin_board_backend.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.request.CategoryUpdateRequest;
import org.example.bulletin_board_backend.dto.response.category.CategoryAdminDto;
import org.example.bulletin_board_backend.dto.response.category.CategoryBreadCrumbDto;
import org.example.bulletin_board_backend.dto.response.category.CategoryResponseDto;
import org.example.bulletin_board_backend.dto.response.category.CategoryTreeResponseDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.example.bulletin_board_backend.mapper.CategoryMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryService {

    private final AdvertisementCategoryRepository categoryRepository;

    private final CategoryMapper categoryMapper;


    //оборачивается через Aspect Around
    public CategoryAdminDto create(CategoryAdminRequest request) {
        log.info("Creating category with name: {}", request.getCategoryName());
        //Без дубликатов
        validateUniqueNameNameAndSlug(request.getCategoryName(),request.getSlug());

        //базовая сущность
        CategoriesEntity entity = buildBaseEntity(request);

        //Обработка в зависимости от наличия родителя
        if (request.getParentId() == null) {
            return createRootCategory(entity);
        } else {
            return createChildCategory(entity, request.getParentId());
        }
    }

    private void validateUniqueNameNameAndSlug(String name,String slug) {
        if(categoryRepository.existsByName(name)) {
            throw  new IllegalArgumentException("Category With Name"+name+"already exists");
        }
        if (categoryRepository.existsBySlug(slug)) {
            throw  new IllegalArgumentException("Category With Slug"+slug+"already exists");
        }
    }
    @Transactional
    protected CategoryAdminDto createRootCategory(CategoriesEntity entity) {
        entity.setParent(null);
        entity.setLevel(1);
        //Получаем Id
        CategoriesEntity saved = categoryRepository.saveAndFlush(entity);
        //Materialized Path
        saved.setPath("." + saved.getId()+".");
        //Сохраняем  path
        CategoriesEntity updated = categoryRepository.save(saved);
        log.info("Category ROOT created successfully: name={}, categoryId={}, path={}",updated.getName(),updated.getId(),updated.getPath());
       // return categoryAdminMapper.toDto(updated);
        return categoryMapper.toCategoryAdminDto(updated);
    }
    @Transactional
    protected CategoryAdminDto createChildCategory(CategoriesEntity entity, Long parentId) {
        //Родитель
        CategoriesEntity parent = categoryRepository.findById(parentId)
                .orElseThrow(() -> new IllegalArgumentException("Parent not found with id: " + parentId));
        categoryRepository.flush();

        //Materialized Path все также
        CategoriesEntity saved = categoryRepository.saveAndFlush(entity);
        //К ребенку дообавляем родителя
        saved.setParent(parent);

        String path = parent.getPath() + saved.getId() + ".";
        saved.setPath(path);
        //Уровень вложенности
        saved.setLevel(path.split("\\.").length - 1);

        //добавляем ребенка к родителю через коллекцию
        parent.addChild(saved);

        CategoriesEntity updated = categoryRepository.save(saved);
        log.info("Category CHILD created successfully: name={}, categoryId={}, path={}",updated.getName(),updated.getId(),updated.getPath());
       // return categoryAdminMapper.toDto(updated);
        return categoryMapper.toCategoryAdminDto(updated);
    }

    public CategoryResponseDto getCategoryById(Long categoryId) {
        CategoriesEntity categoryEntity = categoryRepository.findById(categoryId).orElseThrow(
                ()->new RuntimeException("Такой категории не существует")
        );
        log.info("Get Category byID successfully: data={}",categoryId);
        return categoryMapper.toResponseDto(categoryEntity);
    }

    public List<CategoryResponseDto> getChildrensByParentId(Long parentId) {
        List<CategoriesEntity> categoryEntityList = categoryRepository.findByPathLast(parentId);
        return categoryEntityList.stream().map(categoryMapper::toResponseDto).toList();
    }

    public List<CategoryBreadCrumbDto> getBreadCrumbsById(Long categoryId) {
        var chain = categoryRepository.findParentChain(categoryId).stream().map(categoryMapper::toBreadCrumbDto).toList();
        log.info("Get Category chain by categoryId={} successfully: data={}",categoryId,chain);
        return chain;
    }

    public List<CategoryTreeResponseDto> getTreeCategoriesByIdAndDepth(
            Long categoryId,
            Long depth
    ) {
        List<CategoriesEntity> list = categoryRepository.findParentChain(11L);
        var categoreTree= CategoryTreeResponseDto.builder().build();
        categoreTree.setChildren(List.of(
                CategoryTreeResponseDto.builder().build()
        ));
        return List.of(categoreTree,categoreTree);
    }

    public List<CategoryTreeResponseDto> getTreeCategoriesWithDepth(
            Long depth
    ){

        return List.of(CategoryTreeResponseDto.builder().build());
    }

    @Transactional
    public void deleteCategoryById(Long id) {
        CategoriesEntity categoryEntity = categoryRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Такой категории не существует"));
        if (categoryEntity.getHasChildren()) {
            throw new IllegalArgumentException("Категория имеет дочерние категории");
        }
        categoryRepository.deleteById(id);
        log.info("Category was deleted successfully: categoryId={}",id);
    }


    public CategoryAdminDto updateCategory(CategoryUpdateRequest categoryUpdateRequest) {
        CategoriesEntity categoryEntity = categoryRepository.findById(categoryUpdateRequest.getId())
                .orElseThrow(()-> new IllegalArgumentException("Такой категории не существует"));
        categoryEntity.setName(categoryUpdateRequest.getName());
        var data=categoryRepository.saveAndFlush(categoryEntity);
       // var res= categoryAdminMapper.toDto(data);
        var res= categoryMapper.toCategoryAdminDto(data);
        log.info("Category was updated successfully: categoryId={}",res.getId());
        return res;
    }

    public CategoryAdminDto getCategoryAdminDtoById(Long id) {
        var categoryEntity = categoryRepository.findById(id).orElseThrow(
                ()-> new RuntimeException("")
        );
        return categoryMapper.toCategoryAdminDto(categoryEntity);
//        return CategoryAdminDto.builder()
//                .id(categoryEntity.getId())
//                .parentId(categoryEntity.getParent().getId())
//                .name(categoryEntity.getName())
//                .level(categoryEntity.getLevel())
//                .slug(categoryEntity.getSlug())
//                .sortOrder(categoryEntity.getSortOrder())
//                .path(categoryEntity.getPath())
//                .createdAt(categoryEntity.getCreatedAt())
//               // .hasChilderns(!categoryEntity.getChildren().isEmpty())
//                .build();
    }

    /// UTILITY METHODS ---WARNING--- Refactor
    ///
    private CategoriesEntity buildBaseEntity(
            CategoryAdminRequest categoryAdminRequest
    ) {
        CategoriesEntity categoryEntity = CategoriesEntity.builder()
                .path("")
                .level(1)
                .name(categoryAdminRequest.getCategoryName())
                .slug(categoryAdminRequest.getSlug())
                .sortOrder(0)
                .children(new ArrayList<>())
                .build();
        return categoryEntity;
    }

    public List<CategoryResponseDto> getRootCategories(
    ) {
        List<CategoriesEntity> categoryEntityList = categoryRepository
                .findRootCategories();
        return categoryEntityList.stream().map(categoryMapper::toResponseDto).toList();
    }
}
