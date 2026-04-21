package org.example.bulletin_board_backend.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.attribute.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.request.UpdateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeResponseDto;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeSchemaResponseDto;
import org.example.bulletin_board_backend.dto.response.attribute.CategoryAttributesResponseDto;
import org.example.bulletin_board_backend.entity.AttributeSchemaEntity;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.example.bulletin_board_backend.entity.CategoryAttributeEntity;

import org.example.bulletin_board_backend.entity.attribute.schema.*;
import org.example.bulletin_board_backend.entity.enums.ValueMode;
import org.example.bulletin_board_backend.mapper.AttributeMapper;
import org.example.bulletin_board_backend.repository.*;
import org.example.bulletin_board_backend.service.utility.AttributeConfigValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class AttributeSchemaService {

    private final AttributeRepository attributeRepository;
    private final CategoryAttributeRepository categoryAttributeRepository;
    private final AdvertisementCategoryRepository categoryRepository;
    private final AttributeMapper attributeMapper;
    private final DictionaryRepository dictionaryRepository;
    private final DictionaryTypeRepository dictionaryTypeRepository;
    private final EntityTypeRepository  entityTypeRepository;

    private final AttributeSchemaMapperService schemaMapper;



    //ok
    //TODO ADMIN ROLE
    public AttributeSchemaResponseDto create(CreateAttributeRequest request) {
        AttributeConfig config = request.getConfig();
        if (attributeRepository.existsByName(request.getName())) {
            throw new RuntimeException("Attribute with name " + request.getName() + " already exists");
        }
        // Логика проверки Dictionary (REFERENCE

        validateAttributeConfig(config);

        AttributeSchemaEntity attributeSchemaEntity = attributeMapper.toEntity(request);
        AttributeSchemaEntity result = attributeRepository.save(attributeSchemaEntity);
        return attributeMapper.toSchemaResponse(result);
    }


    //TODO сделать дубликаь AttributeConfig наружу чтобы навесить проверки на поля
    public void validateAttributeConfig(AttributeConfig config) {
        switch (config.getType()) {
            case
                    "REFERENCE" -> AttributeConfigValidator.validateReferenceConfig(
                    (ReferenceConfig) config,
                    entityTypeRepository,
                    attributeRepository,
                    dictionaryTypeRepository
            );
            case "RANGE" -> AttributeConfigValidator.validateRangeConfig((RangeConfig) config);



            case "SELECT" -> AttributeConfigValidator.validateSelectConfig(
                    (SelectConfig) config,
                    dictionaryRepository
            );



            case "TEXT" -> AttributeConfigValidator.validateTextConfig((TextConfig) config);
            default -> throw new IllegalArgumentException("Неизвестный тип атрибута: " + config.getType());
        }
    }

    //ok
    //TODO ADMIN ROLE
    @Transactional
    public void delete(Long attributeId) {
        // Проверяем существует ли атрибут
        AttributeSchemaEntity attribute = attributeRepository.findById(attributeId)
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
    public AttributeSchemaResponseDto findById(Long id) {
        AttributeSchemaEntity attribute = attributeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attribute with id " + id + " not found"));
        return attributeMapper.toSchemaResponse(attribute);
    }


    //TODO ADMIN ROLE
    @Transactional
    public AttributeSchemaResponseDto update(Long id, UpdateAttributeRequest request) {
        //Находим существующий атрибут
        AttributeSchemaEntity attribute = attributeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attribute with id " + id + " not found"));
        //Проверяем уникальность имени (если имя изменилось)
        if (!attribute.getName().equals(request.getName()) &&
                attributeRepository.existsByName(request.getName())) {
            throw new RuntimeException("Attribute with name " + request.getName() + " already exists");
        }
        //Обновляем поля
        attribute.setName(request.getName());

        //Сохраняем обновленный атрибут
        AttributeSchemaEntity updated = attributeRepository.save(attribute);
        return attributeMapper.toSchemaResponse(updated);
    }

    //TODO база ляжет
    @Transactional(readOnly = true)
    public List<AttributeSchemaResponseDto> findAll() {
        List<AttributeSchemaEntity> attributes = attributeRepository.findAll();
        return attributeMapper.toResponseList(attributes);
    }

    @Transactional(readOnly = true)
    public List<AttributeSchemaResponseDto> findByType(AttributeType type) {
        List<AttributeSchemaEntity> attributes = attributeRepository.findAttributeEntitiesByAttributeType((type));
        return attributeMapper.toResponseList(attributes);
    }

    @Transactional
    //для создания
    public CategoryAttributesResponseDto attributesByCategoryId(
            Long categoryId
    ) {
        //check category exist
        CategoriesEntity categoriesEntity=categoryRepository.findById(categoryId).orElseThrow(
                () -> new RuntimeException("Category with id " + categoryId + " not found"));

        //relations Categeory <-> Attribute
        List<CategoryAttributeEntity> attributeRelations =categoryAttributeRepository.findAllByCategoryId(categoryId);


        List<AttributeResponseDto> attributeResponseDtos =
                attributeRelations.stream()
                        .map(CategoryAttributeEntity::getAttribute)
                        .map(this::toResponse)
                        .toList();



        CategoryAttributesResponseDto attributeCat = CategoryAttributesResponseDto.builder()
                .categoryId(categoryId)
                .entityTypeId(categoriesEntity.getEntityTypesEntities().getId())
                .attributes(attributeResponseDtos)
                .build();
        return attributeCat;
    }

    private AttributeResponseDto toResponse(AttributeSchemaEntity entity) {

        ValueMode valueMode=ValueMode.VALUE;
        if (
                ( entity.getAttributeType()==AttributeType.REFERENCE) ||
                        ( entity.getAttributeType()==AttributeType.SELECT)
            ){
            valueMode=ValueMode.ID;
        }

        AttributeResponseDto dto = new AttributeResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setLabel(entity.getLabel());
        dto.setType(entity.getAttributeType().name());
        dto.setValueMode(valueMode);
        dto.setConfig(schemaMapper.mapConfig(entity)); // см. ниже
        return dto;
    }

    //TODO база ляжет
    @Transactional(readOnly = true)
    public List<AttributeSchemaResponseDto> findUnassigned() {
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
