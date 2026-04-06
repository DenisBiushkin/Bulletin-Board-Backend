package org.example.bulletin_board_backend.controllers.all;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.response.advertisement.ListingAdvertisementDto;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.request.AdvertisementRequestDto;
import org.example.bulletin_board_backend.dto.response.advertisement.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.file.FileResponseDto;
import org.example.bulletin_board_backend.dto.response.util.PagedResponseDto;
import org.example.bulletin_board_backend.service.AdvertisementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/api/v1/public/advertisements")
@Tag(name = "Публичный контроллер объявлений", description = "Позволяет получать/редактировать расширенную информацию")
public class AdvertisementController {

    private final AdvertisementService  advertisementService;

    AdvertisementController(AdvertisementService advertisementService) {
        this.advertisementService = advertisementService;
    }
    //Доработать по параметрам



    @GetMapping
    @Operation(summary = "Получение Paged объявлений ",
            description = "Возвращает облегченные объявления для листинга")
    public ResponseEntity<ApiResponse<PagedResponseDto<ListingAdvertisementDto>>> getAdvertisementsPagedList(
            @RequestParam(value = "offset",defaultValue = "0")@Min(0) Integer offset,
            @RequestParam(value = "limit",defaultValue = "20")  @Min(1) @Max(100) Integer limit
    ){
        var data = advertisementService.getPagedListAdvertisements(offset, limit);
        return ResponseEntity.ok(ApiResponse.success(data));
    }





    @GetMapping("/{id}")
    @Operation(summary = "Получение объявления по id", description = "")
    public ResponseEntity<ApiResponse<AdvertisementDto>> getAdvertisementsById(
            @PathVariable("id") @Min(0) Long id){
        var data = advertisementService.getAdvertisementById(id);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @PostMapping
    @Operation(summary = "Создание объявления", description = "")
    public ResponseEntity<ApiResponse<AdvertisementDto>> createAdvertisement(
            @RequestBody AdvertisementRequestDto  advertisementRequestDto
            ){
        AdvertisementDto advertisementDto = advertisementService.create(advertisementRequestDto);
        return ResponseEntity.ok(ApiResponse.success(advertisementDto));
    }

    // ---------Операции с файлами-------
    @PostMapping("/{adId}/files")
    @Operation(summary = "Добавление файлов к объявлению", description = "Возращается список files c url")
    public ResponseEntity<ApiResponse<List<FileResponseDto>>> updateAdvertisement(
            @PathVariable("adId") @Min(1) long advertisementId,
            @RequestParam("files")  List<MultipartFile> files,
            @RequestParam("userId") @Min(1) long userId
            // TODO: Заменить на @AuthenticationPrincipal когда настроим Security
    ){
        List<FileResponseDto> filesDto=advertisementService.addFilesToAdvertisement(userId,advertisementId,files);
        return ResponseEntity.ok(ApiResponse.success(filesDto));
    }

    @DeleteMapping("/{adId}/files")
    @Operation(summary = "Удаление всех файлов у объявления", description = "")
    public ResponseEntity<ApiResponse<AdvertisementDto>> deleteAdvertisement(
            @PathVariable("adId") @Min(1) long advertisementId
    ){
        advertisementService.deleteAllFilesAdvertisementId(advertisementId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // TODO:переделать входные параметры
    @PatchMapping("/{adId}/files")
    @Operation(summary = "Частичное обновление файлов у объявления", description = "")
    public ResponseEntity<ApiResponse<AdvertisementDto>> updateAdvertisementFiles(
            @PathVariable("adId") @Min(1) Long advertisementId,
            @RequestParam("files")  @NotNull List<MultipartFile> files,
            @RequestParam("existingFileIds")@NotNull List<Long> existingFileIds,
            @RequestParam("userId") @Min(1) Long userId

            // TODO: Заменить на @AuthenticationPrincipal когда настроим Security
    ){
        log.info("Advertisement file update request ids:{}",existingFileIds);
        advertisementService.updateFilesAdvertisementId(userId,advertisementId,existingFileIds,files);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PatchMapping("/{adId}/files/positions")
    @Operation(summary = "Обновление позиций показа файлов", description = "")
    public ResponseEntity<ApiResponse<AdvertisementDto>> updateAdvertisementPositions(
            @PathVariable("adId") @Min(1) Long advertisementId,
            @RequestBody List<Integer> positionsId,
            @RequestParam("userId") @Min(1) Long userId
            // TODO: Заменить на @AuthenticationPrincipal когда настроим Security
    ){
        advertisementService.updateFilesPositionsAdvertisement(userId,advertisementId,positionsId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }


}
