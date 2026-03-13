package org.example.bulletin_board_backend.repository.impl;


import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.props.MinioProperties;
import org.example.bulletin_board_backend.repository.StorageRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.io.InputStream;

@Repository
@RequiredArgsConstructor
@Primary//метка что это главная impl для Di
@Slf4j
public class MinioRepository implements StorageRepository {

    private final MinioClient minioClient;
    private final MinioProperties properties;
    private static final String MY_BUCKET_NAME = "my-bucket";
    private static final String DIRECTORY_TYPE = "DIRECTORY";
    private static final String FILE_TYPE = "FILE";

    @Override
    public void upload(
            InputStream stream,
            long size,
            String contentType,
            String objectKey
    ) {

        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(properties.getBucket())
                            .object(objectKey)
                            .stream(stream, size, -1)
                            .contentType(contentType)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Minio upload failed", e);
        }
    }

    @Override
    public void delete(String objectKey) {

        try {

            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(properties.getBucket())
                            .object(objectKey)
                            .build()
            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
