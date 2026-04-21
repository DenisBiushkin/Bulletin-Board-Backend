package org.example.bulletin_board_backend.dto.response.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileMetadataResponse {

    private Long id;
    private String fileName;
    private String folderPath;
    private Long createdBy;
    private LocalDateTime createdAt;
}
