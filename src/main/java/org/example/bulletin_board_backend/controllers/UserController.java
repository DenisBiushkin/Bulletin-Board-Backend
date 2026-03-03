package org.example.bulletin_board_backend.controllers;


import jakarta.validation.constraints.Null;
import org.example.bulletin_board_backend.dto.ApiResponse;
import org.example.bulletin_board_backend.dto.request.UserRequest;
import org.example.bulletin_board_backend.dto.response.UserDto;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.sound.midi.VoiceStatus;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> create(
            @RequestBody UserRequest userRequest
    ) {
        UserDto userDto = userService.create(userRequest);
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }
}
