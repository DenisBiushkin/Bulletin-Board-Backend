package org.example.bulletin_board_backend.service;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.bulletin_board_backend.dto.request.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.request.UpdateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeDto;
import org.example.bulletin_board_backend.entity.enums.AttributeType;
import org.example.bulletin_board_backend.repository.AttributeRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class AttributeService {

    private AttributeRepository attributeRepository;


    public AttributeDto create(@Valid CreateAttributeRequest request) {
        return null;
    }

    public void delete(Long attributeId) {

    }

    public @Nullable AttributeDto findById(Long id) {
        return null;

    }

    public @Nullable AttributeDto update(Long id, @Valid UpdateAttributeRequest request) {
        return null;

    }

    public @Nullable List<AttributeDto> findAll() {
        return null;

    }

    public @Nullable List<AttributeDto> findByType(AttributeType type) {
        return null;
    }

    public @Nullable List<AttributeDto> findUnassigned() {
        return null;
    }
}
