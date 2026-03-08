package org.example.bulletin_board_backend.controllers.admin;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.bulletin_board_backend.dto.ApiResponse;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.request.CategoryUpdateRequest;
import org.example.bulletin_board_backend.dto.response.CategoryAdminDto;
import org.example.bulletin_board_backend.dto.response.PagedResponseDto;
import org.example.bulletin_board_backend.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/categories")
@Tag(name = "Контроллер администрирования категорий", description = "Позволяет администрировать категории")
public class CategoryAdminController {

    final private CategoryService categoryService;

    public CategoryAdminController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(summary = "Создать категорию объявления", description = "В ответе возвращается объект CategoryAdminDto c расширенными полями")
    @PostMapping
    public  ResponseEntity<ApiResponse<CategoryAdminDto>> createCategoryAdmin(@RequestBody CategoryAdminRequest categoryAdminRequest) {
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

}
