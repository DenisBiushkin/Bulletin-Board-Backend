package org.example.bulletin_board_backend.controllers.all;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeSchemaResponseDto;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeType;
import org.example.bulletin_board_backend.service.AttributeSchemaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/attributes")
@Tag(name = "Публичные атрибуты", description = "Публичный read-only API для атрибутов")
public class PublicAttributeController {

    private final AttributeSchemaService attributeSchemaService;

    public PublicAttributeController(AttributeSchemaService attributeSchemaService) {
        this.attributeSchemaService = attributeSchemaService;
    }

    //ok
    @GetMapping("/{id}")
    @Operation(
            summary = "Получить атрибут по ID",
            description = "Возвращает атрибута по его идентификатору"
    )
    public ResponseEntity<ApiResponse<AttributeSchemaResponseDto>> getAttribute(
            @Parameter(description = "ID атрибута", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(attributeSchemaService.findById(id)));
    }

    @GetMapping("/type/{type}")
    @Operation(
            summary = "Найти атрибуты по типу",
            description = "Возвращает список атрибутов указанного типа"
    )
    public ResponseEntity<List<AttributeSchemaResponseDto>> getByType(
            @Parameter(description = "Тип атрибута (SELECT, NUMBER)", required = true, example = "SELECT")
            @PathVariable AttributeType type) {
        return ResponseEntity.ok(attributeSchemaService.findByType(type));
    }

}