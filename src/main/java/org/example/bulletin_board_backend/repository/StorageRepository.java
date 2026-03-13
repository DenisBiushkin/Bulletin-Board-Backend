package org.example.bulletin_board_backend.repository;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

public interface StorageRepository {
    void upload(
            InputStream stream,
            long size,
            String contentType,
            String objectKey
    );
    void delete(String objectKey);

}
