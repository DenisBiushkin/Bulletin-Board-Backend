package org.example.bulletin_board_backend.repository.impl;


import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.entity.enums.FileOwnerType;
import org.example.bulletin_board_backend.minio.FileStorageInfo;
import org.example.bulletin_board_backend.props.MinioProperties;
import org.example.bulletin_board_backend.repository.StorageRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Repository
@RequiredArgsConstructor
@Primary//метка что это главная impl для Di
@Slf4j
//Только InputStream -> Minio
public class MinioRepository implements StorageRepository {

    private final MinioClient minioClient;
    private final MinioProperties properties;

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
            throw new RuntimeException("Upload failed", e);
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
            throw new RuntimeException("Delete failed", e);
        }
    }


    @Override
    public void replace(
            InputStream stream,
            long size,
            String contentType,
            String objectKey
    ) {
        // MinIO overwrite
        upload(stream, size, contentType, objectKey);
    }

    @Override
    public String generateUrl(String path, boolean isPublic){
        try{
            if (isPublic) {
                // Для публичных файлов генерируем ссылку с огромным сроком
                // Или просто возвращаем базовый URL Minio + path, если бакет Public Read
                return minioClient.getPresignedObjectUrl(
                        GetPresignedObjectUrlArgs.builder()
                                .method(Method.GET)
                                .bucket(properties.getBucket())
                                .object(path)
                                .expiry(7, TimeUnit.DAYS)
                                .build());
            } else {
                // Для приватных — строго 15 минут
                return minioClient.getPresignedObjectUrl(
                        GetPresignedObjectUrlArgs.builder()
                                .method(Method.GET)
                                .bucket(properties.getBucket())
                                .object(path)
                                .expiry(15, TimeUnit.MINUTES)
                                .build());
            }
        }catch (Exception e){
            throw new RuntimeException("GetPresignedObjectUrl failed", e);
        }

    }
}
