package org.example.bulletin_board_backend.controllers.all;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.response.category.CategoryBreadCrumbDto;
import org.example.bulletin_board_backend.dto.response.category.CategoryResponseDto;
import org.example.bulletin_board_backend.dto.response.category.CategoryTreeResponseDto;
import org.example.bulletin_board_backend.dto.response.attribute.CategoryAttributesResponseDto;
import org.example.bulletin_board_backend.service.AttributeSchemaService;
import org.example.bulletin_board_backend.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


//Доступен всем
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/public/categories")
@Tag(name = "Публичный контроллер категорий", description = "Позволяет получать категории товаров")
public class CategoryController {
    //применяем ресурсную модель Url
    //т.е какие ресурсы children,parent
    private final CategoryService categoryService;
    private final AttributeSchemaService attributeSchemaService;

    //получить дерево начиная с {id}
    //tree — это не ресурс, а представление данных
    @GetMapping("/tree")
    @Operation(summary = "Получение дерева категорий с заданной глубиной", description = "Метод не реализован")
    public ResponseEntity<ApiResponse<CategoryTreeResponseDto>> getCategoryTree(
            @RequestParam(value = "depth",defaultValue = "3") @Min(1) Integer treeDepth
    ) {
        throw  new UnsupportedOperationException("Not supported yet.");

    }

    //в query id не пихают т.к не REST style
    @GetMapping("/{id}/tree")
    @Operation(summary = "Получение дерева конкретной категорий с заданной глубиной", description = "Метод не реализован")
    public ResponseEntity<ApiResponse<List<CategoryTreeResponseDto> >> getCategoryTreeByStartId(
            @PathVariable("id")  @Min(1) Long categoryId,
            @RequestParam(value = "depth",defaultValue = "3") @Min(1) Long treeDepth
    ){
        List<CategoryTreeResponseDto> treeCategoryList = categoryService.getTreeCategoriesByIdAndDepth(categoryId,treeDepth);
        return ResponseEntity.ok(ApiResponse.success(treeCategoryList));
    }


    @GetMapping("/{id}")
    @Operation(summary = "Получение категории по Id", description = "В ответе возвращается объект CategoryResponseDto")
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
    @Operation(summary = "Получение потомков категории первого уровня", description = "В ответе возвращается список объектов CategoryResponseDto")
    public ResponseEntity<ApiResponse<List<CategoryResponseDto>>>  getCategoryChildrenByParentId(
            @PathVariable("id")  @Min(1) Long categoryId
    ){
        List<CategoryResponseDto> categoryResponseDtoList =categoryService.getChildrensByParentId(categoryId);
        return ResponseEntity.ok(ApiResponse.success(categoryResponseDtoList));
    }

    //APROVED
    //Хлебные крошки Транспорт->Aвтомобили->Легковые->Б/Y
    @GetMapping("/{id}/breadcrumbs")
    @Operation(summary = "Получить навигационную цепочку по Id", description = "В ответе возвращается список объектов CategoryBreadCrumbDto")
    public ResponseEntity<ApiResponse<List<CategoryBreadCrumbDto>>> getCategoryBreadcrumbs(
            @PathVariable("id")  @Min(1) Long categoryId
    ){
        List<CategoryBreadCrumbDto> list = categoryService.getBreadCrumbsById(categoryId);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    //Атрибуты для конкретной категории
    @GetMapping("/{id}/attributes")
    @Operation(summary = "Список доступных атрибутов категории по Id",description = "")
    public ResponseEntity<ApiResponse<CategoryAttributesResponseDto>> getCategoryAttributesByCategoryId(
            @PathVariable("id")  @Min(1) Long categoryId
    ){
        CategoryAttributesResponseDto categoryAttributes = attributeSchemaService
                .attributesByCategoryId(categoryId);
        return ResponseEntity.ok(ApiResponse.success(categoryAttributes));
    }

    @GetMapping("/roots")
    @Operation(summary = "Список основных(root) катергорий",description = "")
    public ResponseEntity<ApiResponse<List<CategoryResponseDto>>>  getRootCategories(

    ){
        List<CategoryResponseDto> categoryResponseDtoList =categoryService.getRootCategories();
        return ResponseEntity.ok(ApiResponse.success(categoryResponseDtoList));
    }


}
