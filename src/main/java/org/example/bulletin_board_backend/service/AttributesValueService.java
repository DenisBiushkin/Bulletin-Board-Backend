package org.example.bulletin_board_backend.service;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeValueResponse;
import org.example.bulletin_board_backend.entity.*;
import org.example.bulletin_board_backend.entity.attribute.schema.ReferenceConfig;
import org.example.bulletin_board_backend.dto.request.attribute.AttributeValueRequest;
import org.example.bulletin_board_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttributesValueService {

    //образы значений
    private final AdvertisementAttributeValue  advertisementAttributeValue;
    //Схемы атрибутов
    private final AttributeRepository  attributeRepository;
    // Словарные значения
    private final DictionaryRepository   dictionaryRepository;
    private final AdvertisementRepository advertisementRepository;
    private final CategoryAttributeRepository categoryAttributeRepository;


    private final EntityTypeRepository entityTypeRepository;
    private final EntityTypeRepository entityTypeEntityRepository;


    public AttributeValueResponse getAttributeValueById(
            Long attributeId
    ){
        return AttributeValueResponse.builder().build();
    }

    @Transactional
    public List<AttributeValueResponse> getAttributeValueByAdvertisementId(
            Long adId
    ) {
       List<AdAttributeValueEntity> adAttributeValueEntities = advertisementAttributeValue
               .findByAdvertisementIdWithSchemasAndDictionary(adId);
       if(adAttributeValueEntities.isEmpty()){
           return new ArrayList<>();
       }

        //каждую сущность значения в DTO ответа
        return adAttributeValueEntities.stream().map(value -> {
            AttributeValueResponse response = new AttributeValueResponse();

            // Данные из схемы атрибута (AttributeEntity)
            AttributeSchemaEntity schema = value.getAttributeSchema();
            response.setAttributeId(schema.getId());
            response.setName(schema.getName());
            response.setSlag(schema.getName());
            response.setLabel(schema.getLabel());
            // Отображаемое название (напр. "Объем двигателя")
            response.setSortOrder(1L);

            // Логика определения текстового представления значения (labelValue)
            response.setLabelValue(determineLabelValue(value));

            // Даты
            response.setCreatedAt(value.getCreatedAt());
            response.setUpdatedAt(value.getUpdatedAt());

            return response;
        }).collect(Collectors.toList());
    }
    private String determineLabelValue(AdAttributeValueEntity value) {
        // Если это ссылка на справочник (REFERENCE)
        if (value.getDictionaryEntry() != null) {
            return value.getDictionaryEntry().getName();
        }

        // Если это числовое значение (RANGE)
        if (value.getNumberValue() != null) {
            // Убираем лишние нули после запятой, если число целое
            double val = value.getNumberValue();
            if (val == (long) val) {
                return String.format("%d", (long) val);
            } else {
                return String.format("%s", val);
            }
        }

        // Если это просто текст (TEXT)
        if (value.getStringValue() != null) {
            return value.getStringValue();
        }

        return "";
    }

   @Transactional
    public void saveAttributes(
            Long adId,
            Long categoryId,
            List<AttributeValueRequest> requests
    ) {
       //проверка на дубликаты ID атрибутов во входящем запросе
       Set<Long> uniqueRequestIds = new HashSet<>();
       for (AttributeValueRequest req : requests) {
           if (!uniqueRequestIds.add(req.getAttributeId())) {
               throw new IllegalArgumentException("Дублирование атрибута в запросе: ID " + req.getAttributeId());
           }
       }

       //все разрешенные ID атрибутов для данной категории из таблицы связи

       Set<Long> allowedAttributeIds = categoryAttributeRepository.findAllAttributeIdsByCategoryId(categoryId);

       // все присланные атрибуты разрешены для этой категории
       for (AttributeValueRequest req : requests) {
           if (!allowedAttributeIds.contains(req.getAttributeId())) {
               throw new IllegalArgumentException(
                       String.format("Атрибут ID %d не разрешен для категории ID %d", req.getAttributeId(), categoryId)
               );
           }
       }
       //ндексируем для проверки иерархии
       Map<Long, AttributeValueRequest> requestMap = requests.stream()
               .collect(Collectors.toMap(AttributeValueRequest::getAttributeId, r -> r));
        //check AttributeID
        //первый SQL
       List<AdAttributeValueEntity> entitiesToSave = new ArrayList<>();
       for (AttributeValueRequest req : requests) {
           //Получаем конфигурацию (схему) атрибута
           AttributeSchemaEntity attributeSchemaEntity = attributeRepository.findById(req.getAttributeId())
                   .orElseThrow(() -> new EntityNotFoundException("Конфиг не найден для ID: " + req.getAttributeId()));

           //Валидация иерархии (только для REFERENCE)
           if (attributeSchemaEntity.getConfig() instanceof ReferenceConfig refConfig) {
               validateHierarchy(req, refConfig, requestMap);
           }

           // DTO -> Entity
           //связать значение с конкретным объявлением
           AdAttributeValueEntity valEntity = mapToEntity(adId, req, attributeSchemaEntity);
           entitiesToSave.add(valEntity);
       }
       advertisementAttributeValue.saveAll(entitiesToSave);

    }

    private AdAttributeValueEntity mapToEntity(Long adId, AttributeValueRequest req, AttributeSchemaEntity attributeSchemaEntity) {
        AdAttributeValueEntity entity = new AdAttributeValueEntity();
        //есть ли объявление
        AdvertisementEntity advertisementEntity = advertisementRepository.findById(adId).orElseThrow(
                EntityNotFoundException::new);
        entity.setAdvertisement(advertisementEntity);
        entity.setAttributeSchema(attributeSchemaEntity);

        //значение как ссылка (оно уже есть в базе надо просто привязать)
        if (req.getUsingValueId()) {
            // Обработка REFERENCE и SELECT (ссылки на словари)
            Long dictId = req.getValueId();
            //В действительности существует ли это значение
            DictionaryEntriesEntity entry = dictionaryRepository.findById(dictId)
                    .orElseThrow(() -> new EntityNotFoundException("Запись в словаре не найдена: " + dictId));

            entity.setDictionaryEntry(entry);
        } else {
            // Обработка RANGE и TEXT (сырые значения)
            String rawValue = req.getValue();

            switch (attributeSchemaEntity.getAttributeType()) {
                case RANGE -> entity.setNumberValue(Double.parseDouble(rawValue));
                case TEXT -> entity.setStringValue(rawValue);
                default -> throw new IllegalArgumentException("Тип " + attributeSchemaEntity.getAttributeType() + " не поддерживает текстовый ввод");
            }
        }
        return entity;
    }
    private void validateHierarchy(
            AttributeValueRequest currentReq,
            ReferenceConfig config,
            Map<Long, AttributeValueRequest> allRequests
    ) {

        // есть ли у этого атрибута родитель в схеме (ReferenceConfig)
        Long parentAttributeId = config.getDependsOn(); // Теперь это Long ID

        if (parentAttributeId == null) {
            return; // Это корневой атрибут (например, Бренд), проверять нечего
        }
        //прислал ли пользователь значение для этого родителя в текущем объявлении
        AttributeValueRequest parentReq = allRequests.get(parentAttributeId);

        if (parentReq == null ||
            parentReq.getValueId() == null
        ) {
            throw new IllegalArgumentException(
                    String.format("Атрибут '%s' зависит от атрибута с ID %d, но значение для него не выбрано.",
                            config.getTargetTypeId(), parentAttributeId)
            );
        }

        //Извлекаем ID из запроса
        Long currentChildValueId = currentReq.getValueId(); // ID Модели (напр. "Corolla")
        Long selectedParentValueId = parentReq.getValueId(); // ID Бренда (напр. "Toyota")

        // запись выбранной модели, чтобы узнать, кто её настоящий родитель
        DictionaryEntriesEntity childValueEntry = dictionaryRepository.findById(currentChildValueId)
                .orElseThrow(() -> new EntityNotFoundException("Запись в справочнике не найдена: " + currentChildValueId));

        // Сравнение
        //берем parent_id из таблицы dictionary_entries и сверяем с тем, что прислал юзер
        //TODO исправить
//        if (!selectedParentValueId.equals(childValueEntry.get())) {
//            throw new IllegalArgumentException(
//                    String.format("Несоответствие иерархии: значение '%s' не принадлежит выбранному родителю (ID %d).",
//                            childValueEntry.getName(), selectedParentValueId)
//            );
//        }
    }


}
