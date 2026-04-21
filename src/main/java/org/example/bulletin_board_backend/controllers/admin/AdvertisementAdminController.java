package org.example.bulletin_board_backend.controllers.admin;


import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.response.category.CategoryAdminDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


//Пока что битый контроллер
@RestController()
@RequestMapping("/apis/v1/admin/advertisements")
@SecurityRequirement(name = "bearerAuth")
public class AdvertisementAdminController {

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryAdminDto>> createCategoryAdmin(
            @RequestBody CategoryAdminRequest categoryAdminRequest) {
        return ResponseEntity.ok(ApiResponse.success(CategoryAdminDto.builder().build()));
    }
}
