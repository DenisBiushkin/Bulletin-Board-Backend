package org.example.bulletin_board_backend.repository;

import java.io.InputStream;
import java.util.List;

public interface StorageRepository {
    void upload(
            InputStream stream,
            long size,
            String contentType,
            String objectKey
    );

//    void uploadMany(List<StorageUploadRequest> files);

    void delete(String objectKey);

    void replace(
            InputStream stream,
            long size,
            String contentType,
            String objectKey
    );

    String generateUrl(String path, boolean isPublic);
}
