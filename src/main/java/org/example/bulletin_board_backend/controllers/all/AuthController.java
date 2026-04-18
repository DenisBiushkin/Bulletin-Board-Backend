package org.example.bulletin_board_backend.controllers.all;


import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.LoginRequest;
import org.example.bulletin_board_backend.dto.request.RegisterRequest;
import org.example.bulletin_board_backend.dto.response.AuthResponse;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/public/auth")
@Tag(name = "Аутентификация", description = "Методы для регистрации, логина и обновления токенов")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Регистрация нового пользователя", description = "Создает аккаунт в Keycloak и локальной БД")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@RequestBody RegisterRequest request) {
        authService.registerUser(request);
        return ResponseEntity.ok(
                ApiResponse.success("User registered successfully", "Registration completed")
        );
    }

    @Operation(summary = "Авторизация пользователя", description = "Обмен логина и пароля на JWT токены")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.loginUser(request);
        return ResponseEntity.ok(
                ApiResponse.success(response, "Login successful")
        );
    }

    @Operation(summary = "Обновление JWT токена", description = "Получение новой пары токенов по Refresh Token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestParam("refresh_token") String refreshToken) {
        AuthResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(
                ApiResponse.success(response, "Token refreshed successfully")
        );
    }

}
