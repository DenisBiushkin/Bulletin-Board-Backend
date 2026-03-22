package org.example.bulletin_board_backend.controllers.all;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.bulletin_board_backend.dto.request.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.request.UpdateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeDto;
import org.example.bulletin_board_backend.entity.enums.AttributeType;
import org.example.bulletin_board_backend.service.AttributeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attributes")
@Tag(name = "Управление атрибутами",
        description = "API для создания, редактирования и управления атрибутами")
public class AttributeController {

    private final AttributeService attributeService;

    public AttributeController(AttributeService attributeService) {
        this.attributeService = attributeService;
    }

    @PostMapping
    @Operation(
            summary = "Создать атрибут",
            description = "Создает новый атрибут без привязки к категории. Требуется роль ADMIN."
    )
    public ResponseEntity<AttributeDto> createAttribute(
            @Parameter(description = "Данные для создания атрибута", required = true)
            @Valid @RequestBody CreateAttributeRequest request) {
        AttributeDto attribute = attributeService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(attribute);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить атрибут по ID",
            description = "Возвращает атрибута по его идентификатору"
    )
    public ResponseEntity<AttributeDto> getAttribute(
            @Parameter(description = "ID атрибута", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(attributeService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить атрибут",
            description = "Обновляет данные существующего атрибута. Требуется роль ADMIN."
    )
    public ResponseEntity<AttributeDto> updateAttribute(
            @Parameter(description = "ID атрибута", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Данные для обновления атрибута", required = true)
            @Valid @RequestBody UpdateAttributeRequest request) {
        return ResponseEntity.ok(attributeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить атрибут",
            description = "Удаляет атрибут, если он не привязан ни к одной категории. Требуется роль ADMIN."
    )
    public ResponseEntity<Void> deleteAttribute(
            @Parameter(description = "ID атрибута", required = true, example = "1")
            @PathVariable Long id) {
        attributeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/type/{type}")
    @Operation(
            summary = "Найти атрибуты по типу",
            description = "Возвращает список атрибутов указанного типа"
    )
    public ResponseEntity<List<AttributeDto>> getByType(
            @Parameter(description = "Тип атрибута (SELECT, NUMBER)", required = true, example = "SELECT")
            @PathVariable AttributeType type) {
        return ResponseEntity.ok(attributeService.findByType(type));
    }

    @GetMapping("/unassigned")
    @Operation(
            summary = "Получить непривязанные атрибуты",
            description = "Возвращает список атрибутов, которые не привязаны ни к одной категории"
    )
    public ResponseEntity<List<AttributeDto>> getUnassignedAttributes() {
        return ResponseEntity.ok(attributeService.findUnassigned());
    }
}