package org.example.bulletin_board_backend.controllers.admin;


import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.bulletin_board_backend.dto.ApiResponse;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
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

    @PostMapping
    public  ResponseEntity<ApiResponse<CategoryAdminDto>> createCategoryAdmin(@RequestBody CategoryAdminRequest categoryAdminRequest) {
        CategoryAdminDto dto=categoryService.create(categoryAdminRequest);
        return ResponseEntity.ok(ApiResponse.success(dto));
      //  return CategoryAdminDto.builder().name(categoryAdminDto.getName()).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteCategoryAdmin(
            @PathVariable("id") @Min(0) Long id) {
        throw  new UnsupportedOperationException("Not supported yet.");

    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponseDto<CategoryAdminDto>>> getPagedCategories(
            @RequestParam(value = "offset",defaultValue = "0")@Min(0) Integer offset,
            @RequestParam(value = "limit",defaultValue = "20")  @Min(1) @Max(100) Integer limit
    ) {
        throw  new UnsupportedOperationException("Not supported yet.");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryAdminDto>> getCategoryById(
            @PathVariable("id") @Min(0) Long id
    ) {
        CategoryAdminDto categoryAdminDto =categoryService.getCategoryAdminDtoById(id) ;
        return ResponseEntity.ok(ApiResponse.success(categoryAdminDto));
    }

}
