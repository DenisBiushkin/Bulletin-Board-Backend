package org.example.bulletin_board_backend.controllers.all;


import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.example.bulletin_board_backend.dto.ApiResponse;
import org.example.bulletin_board_backend.dto.response.CategoryBreadCrumbDto;
import org.example.bulletin_board_backend.dto.response.CategoryResponseDto;
import org.example.bulletin_board_backend.dto.response.CategoryTreeResponseDto;
import org.example.bulletin_board_backend.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


//Доступен всем
@RestController
@RequestMapping("/api/v1/public/categories")
@Tag(name = "Публичный контроллер категорий", description = "Позволяет получать категории товаров")
public class CategoryController {
    //применяем ресурсную модель Url
    //т.е какие ресурсы children,parent
    private CategoryService categoryService;

    CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    //получить дерево начиная с {id}
    //tree — это не ресурс, а представление данных
    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<CategoryTreeResponseDto>> getCategoryTree(
            @RequestParam(value = "depth",defaultValue = "3") @Min(1) Integer treeDepth
    ) {
        throw  new UnsupportedOperationException("Not supported yet.");

    }

    //в query id не пихают т.к не REST style
    @GetMapping("/{id}/tree")
    public ResponseEntity<ApiResponse<CategoryTreeResponseDto>> getCategoryTreeByStartId(
            @RequestParam(value = "depth",defaultValue = "3") @Min(1) Integer treeDepth
    ){
        throw  new UnsupportedOperationException("Not supported yet.");

    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDto>> getCategoryById(
            @PathVariable("id")  @Min(1) Long categoryId
    ){
        CategoryResponseDto categoryResponseDto = categoryService.getCategoryById(categoryId);
        return ResponseEntity.ok(ApiResponse.success(categoryResponseDto));
    }

    //все дети(List category) какой то категории
    //hasChildren всегда Null-Baaaad
    //APROVED
    @GetMapping("/{id}/children")
    public ResponseEntity<ApiResponse<List<CategoryResponseDto>>>  getCategoryChildrenByParentId(
            @PathVariable("id")  @Min(1) Long categoryId
    ){
        List<CategoryResponseDto> categoryResponseDtoList =categoryService.getChildrensByParentId(categoryId);
        return ResponseEntity.ok(ApiResponse.success(categoryResponseDtoList));
    }

    //APROVED
    //Хлебные крошки Транспорт->Aвтомобили->Легковые->Б/Y
    @GetMapping("/{id}/breadcrumbs")
    public ResponseEntity<ApiResponse<List<CategoryBreadCrumbDto>>> getCategoryBreadcrumbs(
            @PathVariable("id")  @Min(1) Long categoryId
    ){
        List<CategoryBreadCrumbDto> list = categoryService.getBreadCrumbsById(categoryId);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

}
