package org.example.bulletin_board_backend.controllers.all;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.AdvertisementSearchRequest;
import org.example.bulletin_board_backend.dto.response.advertisement.ListingAdvertisementDto;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.request.AdvertisementRequestDto;
import org.example.bulletin_board_backend.dto.response.advertisement.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.file.FileResponseDto;
import org.example.bulletin_board_backend.dto.response.util.PagedResponseDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.service.AdvertisementSearchService;
import org.example.bulletin_board_backend.service.AdvertisementService;
import org.example.bulletin_board_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/api/v1/public/advertisements")
@Tag(name = "Публичный контроллер объявлений", description = "Позволяет получать/редактировать расширенную информацию")
@RequiredArgsConstructor
@ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized, Необходима авторизация (отсутствует или неверный токен)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden, недостаточно прав (нужна роль USER или ADMIN)")
})
public class AdvertisementController {

    private final AdvertisementService  advertisementService;

    private final UserService userService;

    private final AdvertisementSearchService searchService;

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
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<AdvertisementDto>> createAdvertisement(
            @RequestBody AdvertisementRequestDto  advertisementRequestDto
            ){
        AdvertisementDto advertisementDto = advertisementService.create(advertisementRequestDto);
        return ResponseEntity.ok(ApiResponse.success(advertisementDto));
    }

    @Operation(summary = "Поиск объявлений по фильтрам",
            description = "Тестирование даже не нюхало этот endpoint")
    @PostMapping("/search")
    public  ResponseEntity<ApiResponse< PagedResponseDto<ListingAdvertisementDto>>> search(
            @RequestBody AdvertisementSearchRequest request
    ) {
        PagedResponseDto<ListingAdvertisementDto> list =searchService.searchAdvertisement(request);
        return ResponseEntity.ok(ApiResponse.success(list));
    }
    // ---------Операции с файлами-------
    @PostMapping(
            path = "/{adId}/files",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE //Swagger показать кнопку загрузки
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Добавление файлов к объявлению", description = "Возращается список files c url")
    public ResponseEntity<ApiResponse<List<FileResponseDto>>> updateAdvertisement(
            @PathVariable("adId") @Min(1) long advertisementId,
            //для сваггер вместо RequestParam
            @RequestPart("files")  List<MultipartFile> files,
            @AuthenticationPrincipal Jwt jwt
    ){
        //TODO сомнительно но ОКЭЙ
        String keycloakId= jwt.getSubject();
        Long internalUserId = userService.findIdByKeycloakId(keycloakId);
        List<FileResponseDto> filesDto=advertisementService.addFilesToAdvertisement(internalUserId,advertisementId,files);
        return ResponseEntity.ok(ApiResponse.success(filesDto));
    }

    @DeleteMapping(
            path = "/{adId}/files"
    )
    @Operation(summary = "Удаление всех файлов у объявления", description = "")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<AdvertisementDto>> deleteAdvertisement(
            @PathVariable("adId") @Min(1) long advertisementId
    ){
        advertisementService.deleteAllFilesAdvertisementId(advertisementId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PatchMapping(
            path = "/{adId}/files",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE //Swagger показать кнопку загрузки
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Частичное обновление файлов у объявления", description = "")
    public ResponseEntity<ApiResponse<AdvertisementDto>> updateAdvertisementFiles(
            @PathVariable("adId") @Min(1) Long advertisementId,
            @RequestPart("files")  @NotNull List<MultipartFile> files,
            @RequestParam("existingFileIds")@NotNull List<Long> existingFileIds,
            @AuthenticationPrincipal Jwt jwt
    ){
        log.info("Advertisement file update request ids:{}",existingFileIds);
        //TODO сомнительно но ОКЭЙ
        String keycloakId= jwt.getSubject();
        Long internalUserId = userService.findIdByKeycloakId(keycloakId);
        advertisementService.updateFilesAdvertisementId(internalUserId,advertisementId,existingFileIds,files);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PatchMapping("/{adId}/files/positions")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Обновление позиций показа файлов", description = "")
    public ResponseEntity<ApiResponse<AdvertisementDto>> updateAdvertisementPositions(
            @PathVariable("adId") @Min(1) Long advertisementId,
            @RequestBody List<Integer> positionsId,
            @AuthenticationPrincipal Jwt jwt
    ){
        //TODO сомнительно но ОКЭЙ
        String keycloakId= jwt.getSubject();
        Long internalUserId = userService.findIdByKeycloakId(keycloakId);
        advertisementService.updateFilesPositionsAdvertisement(internalUserId,advertisementId,positionsId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

}
