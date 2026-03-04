package org.example.bulletin_board_backend.controllers;


import org.example.bulletin_board_backend.dto.ApiResponse;
import org.example.bulletin_board_backend.dto.request.UserRequest;
import org.example.bulletin_board_backend.dto.response.UserResponseDto;
import org.example.bulletin_board_backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> create(
            @RequestBody UserRequest userRequest
    ) {
        UserResponseDto userResponseDto = userService.create(userRequest);
        return ResponseEntity.ok(ApiResponse.success(userResponseDto));
    }
}
