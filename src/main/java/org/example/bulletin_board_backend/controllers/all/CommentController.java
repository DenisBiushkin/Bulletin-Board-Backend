package org.example.bulletin_board_backend.controllers.all;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.CommentCreateDto;
import org.example.bulletin_board_backend.dto.response.CommentResponse;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;


    @PostMapping
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @RequestBody @Valid CommentCreateDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        //поле sub
        String keycloakId = jwt.getSubject();
        CommentResponse response = commentService.createComment(dto, keycloakId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    //TODO Public route
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(
            @PathVariable Long adId
    ) {
        List<CommentResponse> comments = commentService.getCommentsByAdvertisement(adId);
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        commentService.deleteComment(id, jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}