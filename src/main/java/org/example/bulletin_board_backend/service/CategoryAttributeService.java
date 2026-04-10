package org.example.bulletin_board_backend.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.attribute.CategoryAttributeRequest;
import org.example.bulletin_board_backend.dto.request.attribute.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeSchemaResponseDto;
import org.example.bulletin_board_backend.entity.AttributeSchemaEntity;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.example.bulletin_board_backend.entity.CategoryAttributeEntity;
import org.example.bulletin_board_backend.mapper.AttributeMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.example.bulletin_board_backend.repository.AttributeRepository;
import org.example.bulletin_board_backend.repository.CategoryAttributeRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryAttributeService {

    private final CategoryAttributeRepository categoryAttributeRepository;
    private final AdvertisementCategoryRepository categoriesRepository;
    private final AttributeRepository attributeSchemaRepository;
    private final AttributeMapper attributeMapper; // маппер в AttributeResponseDto

    /**
     * Получить все атрибуты категории
     */
    public @Nullable List<AttributeSchemaResponseDto> findByCategoryId(Long categoryId) {
        CategoriesEntity category = categoriesRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: " + categoryId));

        List<CategoryAttributeEntity> links =
                categoryAttributeRepository.findAllByCategoryId(categoryId);

        return links.stream()
                .map(link -> attributeMapper.toSchemaResponse(link.getAttribute()))
                .toList();
    }

    /**
     * Назначить один атрибут категории
     */
    public void assignAttribute(Long categoryId, Long attributeId, CategoryAttributeRequest settings ) {

        CategoriesEntity category = categoriesRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: " + categoryId));

        AttributeSchemaEntity attribute = attributeSchemaRepository.findById(attributeId)
                .orElseThrow(() -> new EntityNotFoundException("Атрибут не найден: " + attributeId));

        boolean exists = categoryAttributeRepository.existsByCategoryIdAndAttributeId(categoryId, attributeId);
        if (exists) {

            throw new RuntimeException("Атрибут уже назначен категории");
        }

        CategoryAttributeEntity link =CategoryAttributeEntity.builder()
                .isEditable(settings.getEditable())
                .isRequired(settings.getRequired())
                .isFilterable(settings.getFilterable())
                .sortOrder(settings.getSortOrder())
                .build();
        link.setCategory(category);
        link.setAttribute(attribute);

        categoryAttributeRepository.save(link);
    }

    /**
     * Удалить один атрибут у категории
     */
    public void unassignAttribute(Long categoryId, Long attributeId) {

        boolean exists = categoryAttributeRepository.existsByCategoryIdAndAttributeId(categoryId, attributeId);
        if (!exists) {
            throw new EntityNotFoundException("Атрибут не назначен категории");
        }

        categoryAttributeRepository.deleteByAttributeAndCategoryId(categoryId, attributeId);
    }

    /**
     * Назначить несколько атрибутов
     */
    public void assignAttributes(Long categoryId, List<Long> attributeIds) {

        CategoriesEntity category = categoriesRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: " + categoryId));

        List<AttributeSchemaEntity> attributes = attributeSchemaRepository.findAllById(attributeIds);

        if (attributes.size() != attributeIds.size()) {
            throw new EntityNotFoundException("Некоторые атрибуты не найдены");
        }

        List<CategoryAttributeEntity> existing =
                categoryAttributeRepository.findAllByCategoryId(categoryId);

        Set<Long> existingIds = existing.stream()
                .map(e -> e.getAttribute().getId())
                .collect(Collectors.toSet());

        List<CategoryAttributeEntity> toSave = new ArrayList<>();

        for (AttributeSchemaEntity attr : attributes) {
            if (!existingIds.contains(attr.getId())) {
                CategoryAttributeEntity link = new CategoryAttributeEntity();
                link.setCategory(category);
                link.setAttribute(attr);
                toSave.add(link);
            }
        }

        categoryAttributeRepository.saveAll(toSave);
    }

    /**
     * Удалить несколько атрибутов
     */
    public void unassignAttributes(Long categoryId, List<Long> attributeIds) {
        throw new RuntimeException("Not implemented");
       // categoryAttributeRepository.deleteAllByCategoryIdAndAttributeIdIn(categoryId, attributeIds);
    }

    /**
     * Создать атрибут и сразу назначить категории
     */
    public AttributeSchemaResponseDto createAndAssign(Long categoryId, @Valid CreateAttributeRequest request) {

        CategoriesEntity category = categoriesRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: " + categoryId));

        // Создаём атрибут
        AttributeSchemaEntity attribute = new AttributeSchemaEntity();
        attribute.setName(request.getName());
        attribute.setLabel(request.getLabel());
       // attribute.setType(request.getType());
        attribute.setConfig(request.getConfig());

        attribute = attributeSchemaRepository.save(attribute);

        // Назначаем
        CategoryAttributeEntity link = new CategoryAttributeEntity();
        link.setCategory(category);
        link.setAttribute(attribute);

        categoryAttributeRepository.save(link);

        return attributeMapper.toSchemaResponse(attribute);
    }
}
