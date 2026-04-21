package org.example.bulletin_board_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentCreateDto {
    @NotNull
    private Long advertisementId;
    @NotBlank(message = "Комментарий не может быть пустым")
    private String content;
}