package org.example.bulletin_board_backend.service;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.response.FileMetadataResponse;
import org.example.bulletin_board_backend.dto.response.FileResponseDto;
import org.example.bulletin_board_backend.entity.FileMetaDataEntity;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.minio.FileStorageInfo;
import org.example.bulletin_board_backend.minio.StoragePathUtils;
import org.example.bulletin_board_backend.repository.FileMetaDataRepository;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
//работает только с
//Данный класс не может существовать без StorageService
//без синхронизации с Minio он просто кастрирован
public class FileMetaDataService {

    private final FileMetaDataRepository fileMetaDataRepository;
    private final UserRepository userRepository;
    public FileMetadataResponse upload(
            FileStorageInfo fileStorageInfo,
            Long createdId
    ) {
        //2 запроса SQL

        UserEntity fileOwner = existFileCreator(createdId);

        FileMetaDataEntity entity = FileMetaDataEntity.builder()
                .fileName(fileStorageInfo.getFileName())
                .folderPath(fileStorageInfo.getFolderPath())
                .originalName(fileStorageInfo.getOriginalFileName())
                .mimeType(fileStorageInfo.getContentType())
                .entityType(StoragePathUtils.getFolderByContentType(fileStorageInfo.getContentType()))
                .size(fileStorageInfo.getSize())
                .owner(fileOwner)
                .build();

        log.debug("file upload started entity:{}",entity);

        var saved= fileMetaDataRepository.save(entity);

        return FileMetadataResponse.builder()
                .id(saved.getId())
                .fileName(saved.getFileName())
                .folderPath(saved.getFolderPath())
                .createdBy(createdId)
                .createdAt(saved.getCreatedAt())
                .build();
    }

    private UserEntity existFileCreator(Long createdId) {
        return userRepository.findById(createdId).orElseThrow(
                ()->  new RuntimeException("Данного пользователя не существует")
        );
    }
}
