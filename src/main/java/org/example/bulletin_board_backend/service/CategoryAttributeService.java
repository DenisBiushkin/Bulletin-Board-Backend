package org.example.bulletin_board_backend.service;

import jakarta.validation.Valid;
import org.example.bulletin_board_backend.dto.request.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeResponseDto;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryAttributeService {

    public @Nullable List<AttributeResponseDto> findByCategoryId(Long categoryId) {
        return null;

    }

    public void assignAttribute(Long categoryId, Long attributeId) {
    }

    public void unassignAttribute(Long categoryId, Long attributeId) {
    }

    public void assignAttributes(Long categoryId, List<Long> attributeIds) {
    }

    public void unassignAttributes(Long categoryId, List<Long> attributeIds) {
    }

    public AttributeResponseDto createAndAssign(Long categoryId, @Valid CreateAttributeRequest request) {
        return null;

    }
}
