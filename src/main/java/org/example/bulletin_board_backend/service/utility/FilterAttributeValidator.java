package org.example.bulletin_board_backend.service.utility;

import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.example.bulletin_board_backend.dto.request.attribute.AttributeFilterRequest;
import org.example.bulletin_board_backend.entity.AttributeSchemaEntity;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeType;
import org.example.bulletin_board_backend.repository.AttributeRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FilterAttributeValidator {
    /**занимается тем чтобы клиент не прислал бяку по типу
     * Text для REFERENCE или диапазон для SELECT
     * проверка идет по схеме атрибутов
     * **/
    private final AttributeRepository attributeSchemaRepository;

    public void validateAll(List<AttributeFilterRequest> filters) throws BadRequestException {

        if (filters == null || filters.isEmpty()) {
            return;
        }

        // 1. Собираем все ID
        Set<Long> ids = filters.stream()
                .map(AttributeFilterRequest::getAttributeId)
                .collect(Collectors.toSet());

        // 2. Загружаем одним запросом
        List<AttributeSchemaEntity> schemas = attributeSchemaRepository.findAllById(ids);

        if (schemas.size() != ids.size()) {
            throw new BadRequestException("Некоторые атрибуты не существуют");
        }

        // 3. Кладём в Map для O(1) доступа
        Map<Long, AttributeSchemaEntity> schemaMap = schemas.stream()
                .collect(Collectors.toMap(AttributeSchemaEntity::getId, s -> s));

        // 4. Валидируем каждый фильтр
        for (AttributeFilterRequest filter : filters) {
            AttributeSchemaEntity schema = schemaMap.get(filter.getAttributeId());
            validateOne(filter, schema);
        }
    }

    private void validateOne(AttributeFilterRequest filter, AttributeSchemaEntity schema) throws BadRequestException {
        AttributeType type = schema.getAttributeType();

        switch (type) {
            case REFERENCE -> validateReference(filter);
            case SELECT -> validateSelect(filter);
            case RANGE -> validateRange(filter);
            case TEXT -> validateText(filter);
            default -> throw new BadRequestException("Неподдерживаемый тип атрибута: " + type);
        }
    }

    // ------------------------Валидаторы потом исправить

    private void validateReference(AttributeFilterRequest f) throws BadRequestException {
        if (isEmpty(f.getDictionaryIds())) {
            throw new BadRequestException("REFERENCE атрибут требует dictionaryIds");
        }
        if (f.getText() != null || f.getFrom() != null || f.getTo() != null) {
            throw new BadRequestException("REFERENCE атрибут не может использовать text или диапазон");
        }
    }

    private void validateSelect(AttributeFilterRequest f) throws BadRequestException {
        if (isEmpty(f.getDictionaryIds())) {
            throw new BadRequestException("SELECT атрибут требует dictionaryIds");
        }
        if (f.getText() != null || f.getFrom() != null || f.getTo() != null) {
            throw new BadRequestException("SELECT атрибут не может использовать text или диапазон");
        }
    }

    private void validateRange(AttributeFilterRequest f) throws BadRequestException {
        if (f.getFrom() == null && f.getTo() == null) {
            throw new BadRequestException("RANGE атрибут требует from/to");
        }
        if (f.getDictionaryIds() != null || f.getText() != null) {
            throw new BadRequestException("RANGE атрибут не может использовать dictionaryIds или text");
        }
    }

    private void validateText(AttributeFilterRequest f) throws BadRequestException {
        if (f.getText() == null || f.getText().isBlank()) {
            throw new BadRequestException("TEXT атрибут требует text");
        }
        if (f.getDictionaryIds() != null || f.getFrom() != null || f.getTo() != null) {
            throw new BadRequestException("TEXT атрибут не может использовать dictionaryIds или диапазон");
        }
    }

    // ---------------- HELPERS ----------------

    private boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }
}

