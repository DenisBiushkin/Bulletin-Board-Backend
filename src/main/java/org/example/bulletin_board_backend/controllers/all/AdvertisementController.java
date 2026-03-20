package org.example.bulletin_board_backend.controllers.all;


import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.bulletin_board_backend.dto.ApiResponse;
import org.example.bulletin_board_backend.dto.request.AdvertisementRequestDto;
import org.example.bulletin_board_backend.dto.response.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.FileResponseDto;
import org.example.bulletin_board_backend.dto.response.PagedResponseDto;
import org.example.bulletin_board_backend.service.AdvertisementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@RestController
@RequestMapping("/api/v1/public/advertisements")
@Tag(name = "Администраторский контроллер объявлений", description = "Позволяет получать/редактировать расширенную информацию")
public class AdvertisementController {

    private final AdvertisementService  advertisementService;

    AdvertisementController(AdvertisementService advertisementService) {
        this.advertisementService = advertisementService;
    }
    //Доработать по параметрам
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponseDto<AdvertisementDto>>> getAdvertisementsPagedList(
            @RequestParam(value = "offset",defaultValue = "0")@Min(0) Integer offset,
            @RequestParam(value = "limit",defaultValue = "20")  @Min(1) @Max(100) Integer limit
    ){
        var data = advertisementService.getPagedListAdvertisements(offset, limit);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdvertisementDto>> getAdvertisementsById(
            @PathVariable("id") @Min(0) Long id){
        var data = advertisementService.getAdvertisementById(id);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AdvertisementDto>> createAdvertisement(
            @RequestBody AdvertisementRequestDto  advertisementRequestDto
            ){
        AdvertisementDto advertisementDto = advertisementService.create(advertisementRequestDto);
        return ResponseEntity.ok(ApiResponse.success(advertisementDto));
    }

    // ---------Операции с файлами-------
    @PostMapping("/{adId}/files")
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
    public ResponseEntity<ApiResponse<AdvertisementDto>> deleteAdvertisement(
            @PathVariable("adId") @Min(1) long advertisementId
    ){
        advertisementService.deleteAllFilesAdvertisementId(advertisementId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

}
