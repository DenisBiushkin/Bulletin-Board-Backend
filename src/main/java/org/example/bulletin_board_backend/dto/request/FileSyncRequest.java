package org.example.bulletin_board_backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Data
public class FileSyncRequest {
    
    @NotNull(message = "Список оставшихся файлов не может быть null")
    private List<Long> existingFileIds; // Те, что юзер НЕ удалил

    private List<MultipartFile> newFiles; // Новые загруженные файлы
    
    @Min(1)
    private Long userId; // Пока нет Security
}