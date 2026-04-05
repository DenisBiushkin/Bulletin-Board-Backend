package org.example.bulletin_board_backend.controllers.all;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryResponseDto;
import org.example.bulletin_board_backend.service.DictionaryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/dictionaries")
@Tag(
        name = "Публичный контроллер справочников",
        description = "Публичный read-only API для справочников (бренды, модели и т.п.)"
)
@RequiredArgsConstructor
public class PublicDictionaryController {

    private final DictionaryService dictionaryService;

    @GetMapping
    @Operation(
            summary = "Получить список значений справочника",
            description = "Возвращает список записей справочника по типу и, опционально, по entityTypeId."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список значений справочника",
            content = @Content(
                    array = @ArraySchema(schema = @Schema(implementation = DictionaryResponseDto.class))
            )
    )
    public List<DictionaryResponseDto> getByType(
            @Parameter(
                    description = "Тип справочника (например: BRAND, MODEL, COLOR)",
                    example = "BRAND",
                    required = true
            )
            @RequestParam("type") String type,

            @Parameter(
                    description = "Идентификатор технического домена (entity_type_id). " +
                            "Если не указан — возвращаются значения без фильтра по домену.",
                    example = "1"
            )
            @RequestParam(value = "entityTypeId", required = false) Long entityTypeId
    ) {
        return dictionaryService.getByTypeAndEntityType(type, entityTypeId);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить значение справочника по ID",
            description = "Возвращает одну запись справочника по её идентификатору."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Запись справочника",
            content = @Content(schema = @Schema(implementation = DictionaryResponseDto.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Запись не найдена"
    )
    public DictionaryResponseDto getById(
            @Parameter(description = "Идентификатор записи справочника", example = "10")
            @PathVariable("id") Long id
    ) {
        return dictionaryService.getByIdPublic(id);
    }

}