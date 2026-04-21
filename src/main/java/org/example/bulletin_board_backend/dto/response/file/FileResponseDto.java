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
public class FileResponseDto {

    private Long id;
    private Long createdBy;
    private String fileName;
    private String url;
    private LocalDateTime createdAt;
}
