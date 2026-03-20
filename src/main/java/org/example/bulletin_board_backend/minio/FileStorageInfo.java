package org.example.bulletin_board_backend.minio;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.enums.FileType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileStorageInfo {

    private String fileName;
    private String originalFileName;
    private Long size;
    private String folderPath;
    private String contentType;
    private FileType entityType;
    private Long duration;
}
