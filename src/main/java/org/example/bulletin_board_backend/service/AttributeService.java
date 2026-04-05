package org.example.bulletin_board_backend.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.request.UpdateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeResponseDto;
import org.example.bulletin_board_backend.dto.response.attribute.CategoryAttributesResponseDto;
import org.example.bulletin_board_backend.entity.AttributeEntity;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.example.bulletin_board_backend.entity.CategoryAttributeEntity;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeConfig;
import org.example.bulletin_board_backend.entity.attribute.schema.ReferenceConfig;
import org.example.bulletin_board_backend.entity.enums.AttributeType;
import org.example.bulletin_board_backend.mapper.AttributeMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.example.bulletin_board_backend.repository.AttributeRepository;
import org.example.bulletin_board_backend.repository.CategoryAttributeRepository;
import org.example.bulletin_board_backend.repository.DictionaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class AttributeService {

    private final AttributeRepository attributeRepository;
    private final CategoryAttributeRepository categoryAttributeRepository;
    private final AdvertisementCategoryRepository categoryRepository;
    private final AttributeMapper attributeMapper;
    private final DictionaryRepository dictionaryRepository;


    //ok
    //TODO ADMIN ROLE
    public AttributeResponseDto create(CreateAttributeRequest request) {
        AttributeConfig config = request.getConfig();
        if (attributeRepository.existsByName(request.getName())) {
            throw new RuntimeException("Attribute with name " + request.getName() + " already exists");
        }
        // Логика проверки Dictionary (REFERENCE)
        if (config instanceof ReferenceConfig refConfig) {
            validateReferenceConfig(refConfig);
        }

        AttributeEntity attributeEntity = attributeMapper.toEntity(request);
        AttributeEntity result = attributeRepository.save(attributeEntity);
        return attributeMapper.toResponse(result);
    }


    //TODO вынести потом в отдельный класс
    private void validateReferenceConfig(ReferenceConfig config) {
        if (config.getRootId() == null) {
            throw new IllegalArgumentException("Для типа REFERENCE поле rootId обязательно");
        }
        // Проверяем, существует ли корень справочника в БД
        boolean exists = dictionaryRepository.existsById(config.getRootId());
        if (!exists) {
            throw new EntityNotFoundException("Указанный rootId " + config.getRootId() + " не найден в справочнике");
        }
    }


    //ok
    //TODO ADMIN ROLE
    @Transactional
    public void delete(Long attributeId) {
        // Проверяем существует ли атрибут
        AttributeEntity attribute = attributeRepository.findById(attributeId)
                .orElseThrow(() -> new RuntimeException("Attribute with id " + attributeId + " not found"));

        // Проверяем, не используется ли атрибут в каких-либо категориях
        boolean isUsedInCategories = categoryAttributeRepository.existsByAttributeId(attributeId);
        if (isUsedInCategories) {
            throw new RuntimeException("Cannot delete attribute: it is being used in categories");
        }

        // Удаляем атрибут
        attributeRepository.delete(attribute);
    }

    //ok
    @Transactional(readOnly = true)
    public AttributeResponseDto findById(Long id) {
        AttributeEntity attribute = attributeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attribute with id " + id + " not found"));
        return attributeMapper.toResponse(attribute);
    }


    //TODO ADMIN ROLE
    @Transactional
    public AttributeResponseDto update(Long id, UpdateAttributeRequest request) {
        //Находим существующий атрибут
        AttributeEntity attribute = attributeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attribute with id " + id + " not found"));
        //Проверяем уникальность имени (если имя изменилось)
        if (!attribute.getName().equals(request.getName()) &&
                attributeRepository.existsByName(request.getName())) {
            throw new RuntimeException("Attribute with name " + request.getName() + " already exists");
        }
        //Обновляем поля
        attribute.setName(request.getName());

        //Сохраняем обновленный атрибут
        AttributeEntity updated = attributeRepository.save(attribute);
        return attributeMapper.toResponse(updated);
    }

    //TODO база ляжет
    @Transactional(readOnly = true)
    public List<AttributeResponseDto> findAll() {
        List<AttributeEntity> attributes = attributeRepository.findAll();
        return attributeMapper.toResponseList(attributes);
    }

    @Transactional(readOnly = true)
    public List<AttributeResponseDto> findByType(AttributeType type) {
        List<AttributeEntity> attributes = attributeRepository.findAttributeEntitiesByAttributeType((type));
        return attributeMapper.toResponseList(attributes);
    }

    @Transactional
    public CategoryAttributesResponseDto attributesByCategoryId(
            Long categoryId
    ) {
        //check category exist
        CategoriesEntity categoriesEntity=categoryRepository.findById(categoryId).orElseThrow(
                () -> new RuntimeException("Category with id " + categoryId + " not found"));

        //relations Categeory <-> Attribute
        List<CategoryAttributeEntity> attributeRelations =categoryAttributeRepository.findAllByCategoryId(categoryId);

        List<AttributeResponseDto> attributeResponseDtos = attributeRelations.stream()
                .map(it -> it.getAttribute()).map(attributeMapper::toResponse).toList();

        CategoryAttributesResponseDto attributeCat = CategoryAttributesResponseDto.builder()
                .categoryId(categoryId)
                .entityTypeId(categoriesEntity.getEntityTypesEntities().getId())
                .attributes(attributeResponseDtos)
                .build();
        return attributeCat;
    }

    //TODO база ляжет
    @Transactional(readOnly = true)
    public List<AttributeResponseDto> findUnassigned() {
//        // Находим все атрибуты
//        List<AttributeEntity> allAttributes = attributeRepository.findAll();
//
//        // Находим ID атрибутов, которые привязаны к категориям
//        List<Long> assignedAttributeIds = categoryAttributeRepository.findAttr();
//
//        // Фильтруем непривязанные атрибуты
//        List<AttributeEntity> unassignedAttributes = allAttributes.stream()
//                .filter(attribute -> !assignedAttributeIds.contains(attribute.getId()))
//                .collect(Collectors.toList());
//
//        return attributeMapper.toResponseList(unassignedAttributes);
        return null;
    }
}
