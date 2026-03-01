package org.example.bulletin_board_backend.controllers;


import org.example.bulletin_board_backend.dto.ApiResponse;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserEntity>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAll()));
    }
}
