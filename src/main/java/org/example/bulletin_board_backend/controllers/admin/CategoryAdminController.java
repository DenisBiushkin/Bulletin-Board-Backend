package org.example.bulletin_board_backend.controllers.admin;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.attribute.CategoryAttributeRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeSchemaResponseDto;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.request.CategoryUpdateRequest;
import org.example.bulletin_board_backend.dto.request.attribute.CreateAttributeRequest;
import org.example.bulletin_board_backend.dto.response.category.CategoryAdminDto;
import org.example.bulletin_board_backend.dto.response.util.PagedResponseDto;
import org.example.bulletin_board_backend.service.CategoryAttributeService;
import org.example.bulletin_board_backend.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/categories")
@Tag(name = "Контроллер администрирования категорий", description = "Позволяет администрировать категории")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CategoryAdminController {

    private final CategoryService categoryService;
    private final CategoryAttributeService categoryAttributeService;

    @Operation(summary = "Создать категорию объявления", description = "В ответе возвращается объект CategoryAdminDto c расширенными полями")
    @PostMapping
    public  ResponseEntity<ApiResponse<CategoryAdminDto>> createCategoryAdmin(
            @RequestBody CategoryAdminRequest categoryAdminRequest
    ) {
        CategoryAdminDto dto=categoryService.create(categoryAdminRequest);
        return ResponseEntity.ok(ApiResponse.success(dto));
      //  return CategoryAdminDto.builder().name(categoryAdminDto.getName()).build();
    }
    @Operation(summary = "Удалить категорию объявления по Id", description = "В ответе возвращается объект ApiResponse")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteCategoryAdmin(
            @PathVariable("id") @Min(1) Long id) {
        categoryService.deleteCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success("Ресурс успешно удален"));
    }

    @Operation(summary = "Редактировать категорию объявления по Id", description = "В ответе возвращается объект CategoryAdminDto c расширенными полями")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryAdminDto>> updateCategoryAdmin(
            @RequestBody CategoryUpdateRequest  categoryUpdateRequest
            ){
        CategoryAdminDto dto=categoryService.updateCategory(categoryUpdateRequest);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @Operation(summary = "Получить Paged категории", description = " МЕТОД НЕ РЕАЛИЗОВАН")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponseDto<CategoryAdminDto>>> getPagedCategories(
            @RequestParam(value = "offset",defaultValue = "0")@Min(0) Integer offset,
            @RequestParam(value = "limit",defaultValue = "20")  @Min(1) @Max(100) Integer limit
    ) {
        throw  new UnsupportedOperationException("Not supported yet.");
    }

    @Operation(summary = "Получить категорию объявления по Id", description = "В ответе возвращается объект CategoryAdminDto c расширенными полями")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryAdminDto>> getCategoryById(
            @PathVariable("id") @Min(0) Long id
    ) {
        CategoryAdminDto categoryAdminDto =categoryService.getCategoryAdminDtoById(id) ;
        return ResponseEntity.ok(ApiResponse.success(categoryAdminDto));
    }

    //связи атрибутов

    @GetMapping("{categoryId}/attributes")
    @Operation(
            summary = "Получить все атрибуты категории",
            description = "Возвращает список всех атрибутов, связанных с указанной категорией"
    )
    public ResponseEntity<List<AttributeSchemaResponseDto>> getCategoryAttributes(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(categoryAttributeService.findByCategoryId(categoryId));
    }

    @PostMapping("{categoryId}/attributes/{attributeId}")
    @Operation(
            summary = "Привязать атрибут к категории",
            description = "Привязывает существующий атрибут к указанной категории. Требуется роль ADMIN."
    )
    public ResponseEntity<Void> assignAttributeToCategory(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId,
            @Parameter(description = "ID атрибута", required = true, example = "5")
            @PathVariable Long attributeId,
            @RequestBody CategoryAttributeRequest settings
    ) {
        categoryAttributeService.assignAttribute(categoryId, attributeId,settings);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("{categoryId}/attributes/{attributeId}")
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

    @PostMapping("{categoryId}/attributes")
    @Operation(
            summary = "Создать и привязать атрибут к категории",
            description = "Создает новый атрибут и сразу привязывает его к указанной категории. Требуется роль ADMIN."
    )
    public ResponseEntity<AttributeSchemaResponseDto> createAndAssignAttribute(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId,
            @Parameter(description = "Данные для создания атрибута", required = true)
            @Valid @RequestBody CreateAttributeRequest request) {
        AttributeSchemaResponseDto attribute = categoryAttributeService.createAndAssign(categoryId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(attribute);
    }

}
