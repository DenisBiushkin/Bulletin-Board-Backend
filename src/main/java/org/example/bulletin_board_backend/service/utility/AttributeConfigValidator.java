package org.example.bulletin_board_backend.service.utility;

import jakarta.persistence.EntityNotFoundException;
import org.example.bulletin_board_backend.entity.attribute.schema.*;
import org.example.bulletin_board_backend.entity.enums.DictionaryType;
import org.example.bulletin_board_backend.repository.AttributeRepository;
import org.example.bulletin_board_backend.repository.EntityTypeRepository;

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
            AttributeRepository attributeRepository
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
        if (config.getTargetType() == null) {
            throw new IllegalArgumentException(
                    "Для типа REFERENCE поле targetType обязательно"
            );
        }

        //Если targetType != BRAND → dependsOn обязателен
        if (config.getTargetType() != DictionaryType.BRAND && config.getDependsOn() == null) {
            throw new IllegalArgumentException(
                    "Этот тип REFERENCE является зависимым и требует указания dependsOn"
            );
        }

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
    public static void validateSelectConfig(SelectConfig config) {

        //options обязателен
        if (config.getOptions() == null || config.getOptions().isEmpty()) {
            throw new IllegalArgumentException("Для SelectConfig список options обязателен и не может быть пустым");
        }

        //Проверка уникальности
        long distinct = config.getOptions().stream()
                .map(Option::getValue)
                .distinct()
                .count();

        if (distinct != config.getOptions().size()) {
            throw new IllegalArgumentException("Список options содержит дублирующиеся значения");
        }

        //Если multiselect = false → minItems/maxItems запрещены
        if (Boolean.FALSE.equals(config.getMultiselect())) {
            if (config.getMinItems() != null || config.getMaxItems() != null) {
                throw new IllegalArgumentException(
                        "Для одиночного выбора (multiselect=false) поля minItems/maxItems запрещены"
                );
            }
            return;
        }

        // 4. multiselect = true → проверяем min/max
        Integer min = config.getMinItems();
        Integer max = config.getMaxItems();
        int optionCount = config.getOptions().size();

        if (min != null && min < 0) {
            throw new IllegalArgumentException("minItems не может быть отрицательным");
        }

        if (max != null && max < 0) {
            throw new IllegalArgumentException("maxItems не может быть отрицательным");
        }

        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException("minItems не может быть больше maxItems");
        }

        if (max != null && max > optionCount) {
            throw new IllegalArgumentException(
                    "maxItems (" + max + ") не может превышать количество опций: " + optionCount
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
