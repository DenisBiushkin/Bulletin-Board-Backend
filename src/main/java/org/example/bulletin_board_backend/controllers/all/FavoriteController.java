package org.example.bulletin_board_backend.controllers.all;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.advertisement.ListingAdvertisementDto;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
@Tag(name = "Избранное", description = "Управление списком избранных объявлений текущего пользователя")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "Добавить объявление в избранное",
               description = "Связывает текущего пользователя с объявлением. Дубликаты игнорируются.")
    @PostMapping("/{adId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<Void>> addToFavorites(
            @PathVariable @Parameter(description = "ID объявления") Long adId,
            @AuthenticationPrincipal @Parameter(hidden = true) Jwt jwt
    ) {
        favoriteService.addToFavorites(adId, jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(null));
    }

    @Operation(summary = "Получить мои избранные объявления", 
               description = "Возвращает полный список объявлений, которые текущий пользователь добавил в избранное.")
    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<List<ListingAdvertisementDto>>> getMyFavorites(
            @AuthenticationPrincipal @Parameter(hidden = true) Jwt jwt
    ) {
        var favorites = favoriteService.getMyFavorites(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(favorites));
    }

    @Operation(summary = "Удалить объявление из избранного")
    @DeleteMapping("/{adId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<Void>> removeFromFavorites(
            @PathVariable @Parameter(description = "ID объявления") Long adId,
            @AuthenticationPrincipal @Parameter(hidden = true) Jwt jwt
    ) {
        favoriteService.removeFromFavorites(adId, jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}