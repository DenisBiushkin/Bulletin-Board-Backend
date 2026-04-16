package org.example.bulletin_board_backend.service;


import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.request.CategoryUpdateRequest;
import org.example.bulletin_board_backend.dto.response.CategoryAdminDto;
import org.example.bulletin_board_backend.dto.response.CategoryBreadCrumbDto;
import org.example.bulletin_board_backend.dto.response.CategoryResponseDto;
import org.example.bulletin_board_backend.dto.response.CategoryTreeResponseDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.example.bulletin_board_backend.mapper.CategoryAdminMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CategoryService {
    private final CategoryAdminMapper categoryAdminMapper;
    private final AdvertisementCategoryRepository categoryRepository;

    public  CategoryService(AdvertisementCategoryRepository categoryRepository, CategoryAdminMapper categoryAdminMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryAdminMapper = categoryAdminMapper;
    }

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
        log.info("Created root category with id: {}, path: {}", updated.getId(), updated.getPath());
        return categoryAdminMapper.toDto(updated);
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

        return categoryAdminMapper.toDto(updated);
    }

    public CategoryResponseDto getCategoryById(Long categoryId) {
        CategoriesEntity categoryEntity = categoryRepository.findById(categoryId).orElseThrow(
                ()->new RuntimeException("Такой категории не существует")
        );
        return toDto(categoryEntity);
    }

    public List<CategoryResponseDto> getChildrensByParentId(Long parentId) {
        List<CategoriesEntity> categoryEntityList = categoryRepository.findByPathLast(parentId);
        return categoryEntityList.stream().map(this::toDto).toList();
    }

    public List<CategoryBreadCrumbDto> getBreadCrumbsById(Long categoryId) {
        return categoryRepository.findParentChain(categoryId).stream().map(this::toBreadCrumbDto).toList();
    }

    public List<CategoryTreeResponseDto> getTreeCategoriesByIdAndDepth(
            Long categoryId,
            Long depth
    ) {
        List<CategoriesEntity> list = categoryRepository.findParentChain(11L);

        //так то path уникальный
        //но на всякий случай
//        Map<String,CategoriesEntity> groupedByPathCategory= list.stream().collect(
//                Collectors.toMap(
//                        CategoriesEntity::getPath,  // ключ
//                        Function.identity()         // значение
//                )
//        );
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
    }


    public CategoryAdminDto updateCategory(CategoryUpdateRequest categoryUpdateRequest) {
        CategoriesEntity categoryEntity = categoryRepository.findById(categoryUpdateRequest.getId())
                .orElseThrow(()-> new IllegalArgumentException("Такой категории не существует"));
        categoryEntity.setName(categoryUpdateRequest.getName());
        var data=categoryRepository.saveAndFlush(categoryEntity);
        return categoryAdminMapper.toDto(data);
    }

    /// UTILITY METHODS ---WARNING--- Refactor
    ///
    private CategoryBreadCrumbDto toBreadCrumbDto(CategoriesEntity categoryEntity) {
        return CategoryBreadCrumbDto.builder()
                .name(categoryEntity.getName())
                .id(categoryEntity.getId())
                .slug(categoryEntity.getSlug())
                .sortOrder(categoryEntity.getLevel().longValue())
                .build();
    }
    private CategoryResponseDto toDto(CategoriesEntity categoryEntity) {
        return CategoryResponseDto.builder()
                .id(categoryEntity.getId())
                .name(categoryEntity.getName())
                .level(categoryEntity.getLevel())
                .slag(categoryEntity.getSlug())
                .hasChildren(categoryEntity.getHasChildren())
                .build();
    }

    public CategoryAdminDto getCategoryAdminDtoById(Long id) {
        var categoryEntity = categoryRepository.findById(id).orElseThrow(
                ()-> new RuntimeException("")
        );
        return CategoryAdminDto.builder()
                .id(categoryEntity.getId())
                .parentId(categoryEntity.getParent().getId())
                .name(categoryEntity.getName())
                .level(categoryEntity.getLevel())
                .slug(categoryEntity.getSlug())
                .sortOrder(categoryEntity.getSortOrder())
                .path(categoryEntity.getPath())
                .createdAt(categoryEntity.getCreatedAt())
               // .hasChilderns(!categoryEntity.getChildren().isEmpty())
                .build();
    }
    private CategoriesEntity buildBaseEntity(
            CategoryAdminRequest categoryAdminRequest
    ) {
        CategoriesEntity categoryEntity = CategoriesEntity.builder()
                //Боже какой я даун
                // .id(categoryAdminRequest.getParentId())
                .path("")
                .level(1)
                .name(categoryAdminRequest.getCategoryName())
                .slug(categoryAdminRequest.getSlug())
                .sortOrder(0)
                .children(new ArrayList<>())
                .build();
        return categoryEntity;
    }



}
