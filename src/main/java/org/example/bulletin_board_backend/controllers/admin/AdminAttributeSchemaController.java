package org.example.bulletin_board_backend.controllers.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Null;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.request.attribute.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.request.UpdateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeSchemaResponseDto;
import org.example.bulletin_board_backend.service.AttributeSchemaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/attributes-schema")
@Tag(name = "Управление атрибутами",
        description = "API для создания, редактирования и управления атрибутами")
@SecurityRequirement(name = "bearerAuth")
public class AdminAttributeSchemaController {

    private final AttributeSchemaService attributeSchemaService;

    public AdminAttributeSchemaController(AttributeSchemaService attributeSchemaService) {
        this.attributeSchemaService = attributeSchemaService;
    }

    //TODO ADMIN ROLE
    @PostMapping
    @Operation(
            summary = "Создать атрибут",
            description = "Создает новый атрибут без привязки к категории. Требуется роль ADMIN."
    )
    public ResponseEntity<ApiResponse<AttributeSchemaResponseDto>> createAttribute(
            @Parameter(description = "Данные для создания атрибута", required = true)
            @RequestBody CreateAttributeRequest request) {
        AttributeSchemaResponseDto attribute = attributeSchemaService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(attribute));
    }


    //ok
    //TODO ADMIN ROLE
    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить атрибут",
            description = "Обновляет данные существующего атрибута. Требуется роль ADMIN."
    )
    public ResponseEntity<ApiResponse<AttributeSchemaResponseDto>> updateAttribute(
            @Parameter(description = "ID атрибута", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Данные для обновления атрибута", required = true)
            @Valid @RequestBody UpdateAttributeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(attributeSchemaService.update(id, request)));
    }

    //TODO ADMIN ROLE
    //ok
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить атрибут",
            description = "Удаляет атрибут, если он не привязан ни к одной категории. Требуется роль ADMIN."
    )
    public ResponseEntity<ApiResponse<Null>> deleteAttribute(
            @Parameter(description = "ID атрибута", required = true, example = "1")
            @PathVariable Long id) {
        attributeSchemaService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }


    @GetMapping("/unassigned")
    @Operation(
            summary = "Получить непривязанные атрибуты",
            description = "Возвращает список атрибутов, которые не привязаны ни к одной категории"
    )
    public ResponseEntity<List<AttributeSchemaResponseDto>> getUnassignedAttributes() {
        return ResponseEntity.ok(attributeSchemaService.findUnassigned());
    }

    @GetMapping("/all")
    @Operation(
            summary = "Получить все схемы атрибутов",
            description = "Возвращает список схем атрибутов"
    )
    public ResponseEntity<List<AttributeSchemaResponseDto>> getAllAttributesSchema() {
        return ResponseEntity.ok(attributeSchemaService.findAll());
    }
}