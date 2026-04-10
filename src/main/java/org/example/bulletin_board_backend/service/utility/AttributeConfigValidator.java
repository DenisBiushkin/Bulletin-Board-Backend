package org.example.bulletin_board_backend.service.utility;

import jakarta.persistence.EntityNotFoundException;
import org.example.bulletin_board_backend.entity.attribute.schema.*;
import org.example.bulletin_board_backend.repository.AttributeRepository;
import org.example.bulletin_board_backend.repository.DictionaryRepository;
import org.example.bulletin_board_backend.repository.DictionaryTypeRepository;
import org.example.bulletin_board_backend.repository.EntityTypeRepository;

import java.util.List;
import java.util.Objects;

public final class AttributeConfigValidator {

    private AttributeConfigValidator() {
        // Utility class
    }

    // ============================
    // REFERENCE
    // ============================
    public static void validateReferenceConfig(
            ReferenceConfig config,
            EntityTypeRepository entityTypeRepository,
            AttributeRepository attributeRepository,
            DictionaryTypeRepository dictionaryTypeRepository
    ) {

        //entityTypeId обязателен
        if (config.getEntityTypeId() == null) {
            throw new IllegalArgumentException(
                    "Для типа REFERENCE поле entityTypeId обязательно"
            );
        }

        //Проверяем существование entityTypeId
        boolean exists = entityTypeRepository.existsById(config.getEntityTypeId());
        if (!exists) {
            throw new EntityNotFoundException(
                    "Указанный entityTypeId " + config.getEntityTypeId() + " не найден в справочнике"
            );
        }

        // 3. targetType обязателен
        if (config.getTargetTypeId() == null) {
            throw new IllegalArgumentException(
                    "Для типа REFERENCE поле targetType обязательно"
            );
        }

        dictionaryTypeRepository.findById(config.getTargetTypeId()).orElseThrow(
                ()->new EntityNotFoundException("Этот тип REFERENCE не найден"));
//        //Если targetType != BRAND → dependsOn обязателен
//        if (config.getTargetType() != DictionaryType.BRAND && config.getDependsOn() == null) {
//            throw new IllegalArgumentException(
//                    "Этот тип REFERENCE является зависимым и требует указания dependsOn"
//            );
//        }

        //Проверяем dependsOn, если указан
        if (config.getDependsOn() != null) {
            boolean dependencyExists = attributeRepository.existsById(config.getDependsOn());
            if (!dependencyExists) {
                throw new EntityNotFoundException(
                        "Поле dependsOn указывает на несуществующий атрибут: " + config.getDependsOn()
                );
            }
        }
    }

    // ============================
    // RANGE
    // ============================
    public static void validateRangeConfig(RangeConfig config) {

        Integer min = config.getMin();
        Integer max = config.getMax();

        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException(
                    "Поле min (" + min + ") не может быть больше max (" + max + ")"
            );
        }

        if (config.getUnit() != null && config.getUnit().isBlank()) {
            throw new IllegalArgumentException("Поле unit не может быть пустой строкой");
        }
    }

    // ============================
    // SELECT
    // ============================
    public static void validateSelectConfig(
            SelectConfig config,
            DictionaryRepository dictionaryRepository
    ) {
        List<Long> ids = config.getDictionaryIds();

        //проверка на null/empty
        if (ids == null || ids.isEmpty()) {
            if (config.getMinItems() != null && config.getMinItems() > 0) {
                throw new IllegalArgumentException("Список dictionaryIds пуст, но minItems требует выбора элементов");
            }
            return;
        }

        //Проверка соответствия minItems и maxItems размеру списка
        int totalIds = ids.size();

        if (config.getMinItems() != null && totalIds < config.getMinItems()) {
            throw new IllegalArgumentException(
                    "Количество доступных элементов (" + totalIds + ") меньше минимально требуемого (" + config.getMinItems() + ")"
            );
        }

        if (config.getMaxItems() != null && totalIds < config.getMaxItems()) {
            //нельзя требовать от пользователя выбрать 5 элементов, если в списке всего 3
            throw new IllegalArgumentException(
                    "Количество доступных элементов (" + totalIds + ") меньше максимально возможного выбора (" + config.getMaxItems() + ")"
            );
        }

        //Проверка существования всех ID в базе данных (одним запросом)
        long foundCount = dictionaryRepository.countByIdIn(ids);

        if (foundCount != totalIds) {
            throw new EntityNotFoundException(
                    "Ошибка валидации: один или несколько ID из списка dictionaryIds не найдены в базе."
            );
        }
    }
    // ============================
    // TEXT
    // ============================
    public static void validateTextConfig(TextConfig config) {

        if (config.getMaxLength() != null && config.getMaxLength() <= 0) {
            throw new IllegalArgumentException("maxLength должен быть положительным числом");
        }

        if (config.getPlaceholder() != null && config.getPlaceholder().isBlank()) {
            throw new IllegalArgumentException("placeholder не может быть пустой строкой");
        }
    }
}
