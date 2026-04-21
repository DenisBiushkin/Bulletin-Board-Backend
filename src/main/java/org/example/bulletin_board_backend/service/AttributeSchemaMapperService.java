package org.example.bulletin_board_backend.service;



import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeResponseDto;
import org.example.bulletin_board_backend.dto.response.attribute.config.*;
import org.example.bulletin_board_backend.entity.AttributeSchemaEntity;
import org.example.bulletin_board_backend.entity.CategoryAttributeEntity;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeType;
import org.example.bulletin_board_backend.entity.attribute.schema.SelectConfig;
import org.example.bulletin_board_backend.repository.DictionaryRepository;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
//т.к в SELECT данные не хранятся теперб а ссылаются на словарь в Dictionary
//нам заранее надо их достать
public class AttributeSchemaMapperService {

    private final DictionaryRepository dictionaryRepository; // для SELECT и REFERENCE
    private final ObjectMapper objectMapper;

    public AttributeResponseDto map(
            AttributeSchemaEntity schema,
            CategoryAttributeEntity categoryAttr
    ) {
        AttributeResponseDto dto = new AttributeResponseDto();

        dto.setId(schema.getId());
        dto.setName(schema.getName());
        dto.setLabel(schema.getLabel());
        dto.setType(schema.getAttributeType().name());

        AttributeConfigResponse config = mapConfig(schema);
        dto.setConfig(config);

        return dto;
    }

    public AttributeConfigResponse mapConfig(AttributeSchemaEntity schema) {

        AttributeType type = schema.getAttributeType();

        switch (type) {

            case SELECT -> {
                SelectConfig selectConfig = (SelectConfig) schema.getConfig();
                SelectConfigResponse cfg = objectMapper.convertValue(
                        schema.getConfig(),
                        SelectConfigResponse.class
                );

                // подгружаем values
                List<ReferenceValueResponse> values = loadSelectValues(selectConfig.getDictionaryIds());

                cfg.setValues(values);
                return cfg;
            }

            case REFERENCE -> {
                ReferenceConfigResponse cfg = objectMapper.convertValue(
                        schema.getConfig(),
                        ReferenceConfigResponse.class
                );

                if ("inline".equals(cfg.getLoad())) {
                    List<ReferenceValueResponse> values =
                            loadReferenceValues(cfg.getEntityTypeId(), cfg.getTargetTypeId());
                    cfg.setValues(values);
                }

                return cfg;
            }

            case RANGE -> {
                return objectMapper.convertValue(
                        schema.getConfig(),
                        RangeConfigResponse.class
                );
            }

            case TEXT -> {
                return objectMapper.convertValue(
                        schema.getConfig(),
                        TextConfigResponse.class
                );
            }

            default -> throw new IllegalStateException("Unknown type: " + type);
        }
    }
    /// Треш угар и садомия
    /**
     * SELECT → inline values
     * dictionaryIds = список id значений словаря
     */
    public List<ReferenceValueResponse> loadSelectValues(List<Long> dictionaryIds) {

        if (dictionaryIds == null || dictionaryIds.isEmpty()) {
            return List.of();
        }

        return dictionaryRepository.findAllById(dictionaryIds)
                .stream()
                .map(entry -> new ReferenceValueResponse(
                        entry.getId(),
                        entry.getName() != null ? entry.getName() : "ERROR MAPPING"
                ))
                .toList();
    }

    /**
     * REFERENCE → загрузка значений из словаря по entityTypeId + targetTypeId
     */
    public List<ReferenceValueResponse> loadReferenceValues(Long entityTypeId, Long targetTypeId) {

        if (entityTypeId == null || targetTypeId == null) {
            return List.of();
        }

        return dictionaryRepository
                .findByEntityTypeIdAndTargetTypeId(entityTypeId, targetTypeId)
                .stream()
                .map(entry -> new ReferenceValueResponse(
                        entry.getId(),
                        entry.getName() != null ? entry.getName() : "ERROR MAPPING"
                ))
                .toList();
    }
}