package org.example.bulletin_board_backend.controllers.all;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.bulletin_board_backend.dto.request.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeDto;
import org.example.bulletin_board_backend.service.CategoryAttributeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories/{categoryId}/attributes")
@Tag(name = "Связи категорий и атрибутов",
        description = "API для управления связями между категориями и атрибутами")
public class CategoryAttributeRelationController {

    private final CategoryAttributeService categoryAttributeService;

    public CategoryAttributeRelationController(CategoryAttributeService categoryAttributeService) {
        this.categoryAttributeService = categoryAttributeService;
    }

    @GetMapping
    @Operation(
            summary = "Получить все атрибуты категории",
            description = "Возвращает список всех атрибутов, связанных с указанной категорией"
    )
    public ResponseEntity<List<AttributeDto>> getCategoryAttributes(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(categoryAttributeService.findByCategoryId(categoryId));
    }

    @PostMapping("/{attributeId}")
    @Operation(
            summary = "Привязать атрибут к категории",
            description = "Привязывает существующий атрибут к указанной категории. Требуется роль ADMIN."
    )
    public ResponseEntity<Void> assignAttributeToCategory(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId,
            @Parameter(description = "ID атрибута", required = true, example = "5")
            @PathVariable Long attributeId) {
        categoryAttributeService.assignAttribute(categoryId, attributeId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{attributeId}")
    @Operation(
            summary = "Отвязать атрибут от категории",
            description = "Удаляет связь между атрибутом и категорией. Требуется роль ADMIN."
    )
    public ResponseEntity<Void> unassignAttributeFromCategory(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId,
            @Parameter(description = "ID атрибута", required = true, example = "5")
            @PathVariable Long attributeId) {
        categoryAttributeService.unassignAttribute(categoryId, attributeId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    @Operation(
            summary = "Создать и привязать атрибут к категории",
            description = "Создает новый атрибут и сразу привязывает его к указанной категории. Требуется роль ADMIN."
    )
    public ResponseEntity<AttributeDto> createAndAssignAttribute(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId,
            @Parameter(description = "Данные для создания атрибута", required = true)
            @Valid @RequestBody CreateAttributeRequest request) {
        AttributeDto attribute = categoryAttributeService.createAndAssign(categoryId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(attribute);
    }
}