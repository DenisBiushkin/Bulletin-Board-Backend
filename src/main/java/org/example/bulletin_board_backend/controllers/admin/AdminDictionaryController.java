package org.example.bulletin_board_backend.controllers.admin;


import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.request.DictionaryEntryRequest;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryAdminResponse;
import org.example.bulletin_board_backend.entity.enums.DictionaryType;
import org.example.bulletin_board_backend.service.DictionaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/admin/dictionaries")
@RequiredArgsConstructor
@Tag(name = "Справочники", description = "Управление иерархическими данными (бренды, модели и др.)")
@SecurityRequirement(name = "bearerAuth")
public class AdminDictionaryController {

    private final DictionaryService service;

    //TODO ONLY ADMIN ROLE
    @PostMapping
    @Operation(summary = "Создать запись", description = "Добавляет новую позицию в справочник (например, новую марку или модель)")
    public ResponseEntity<ApiResponse<DictionaryAdminResponse>> create(
            @RequestBody DictionaryEntryRequest dto) {

        DictionaryAdminResponse result = service.create(dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result));
    }


    @GetMapping("/{id}")
    @Operation(summary = "Получить по ID", description = "Возвращает полную информацию о записи справочника")
    public ResponseEntity<ApiResponse<DictionaryAdminResponse>> getOne(
            @PathVariable Long id) {

        DictionaryAdminResponse result = service.getById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping
    @Operation(summary = "Получить список значений", description = "Возвращает список записей по типу и родителю (для зависимых списков)")
    public ResponseEntity<ApiResponse<List<DictionaryAdminResponse>>> getValues(
            @RequestParam(required = false) Long parentId,
            @RequestParam Long typeId ) {

        List<DictionaryAdminResponse> results = service.getChildren(parentId, typeId);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    //TODO ONLY ADMIN ROLE
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить запись", description = "Удаляет запись и всех её потомков (каскадно)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    //TODO ONLY ADMIN ROLE
    @PostMapping("/bulk")
    @Operation(summary = "Массовое создание", description = "Принимает список объектов для одновременного добавления")
    public ResponseEntity<ApiResponse<List<DictionaryAdminResponse>>> createBulk(
            @RequestBody List<DictionaryEntryRequest> dtos) {

        List<DictionaryAdminResponse> results = service.createBulk(dtos);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(results));
    }
}
