package org.example.bulletin_board_backend.service;


import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.entity.enums.FileOwnerType;
import org.example.bulletin_board_backend.minio.PathComponents;
import org.example.bulletin_board_backend.minio.StoragePathUtils;
import org.example.bulletin_board_backend.minio.FileStorageInfo;
import org.example.bulletin_board_backend.repository.StorageRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class StorageService {
    //не зависим от реализации Minio или Amazon
    private final StorageRepository storageRepository;

    public StorageService (StorageRepository storageRepository) {
        this.storageRepository = storageRepository;
    }

    public FileStorageInfo upload(
            MultipartFile file,
            FileOwnerType fileOwnerType,
            Long entityId
    ) {
        try {
            //Чекнуть вес файла
            String objectKey = StoragePathUtils.generatePath(fileOwnerType,entityId,file);
            storageRepository.upload(
                    file.getInputStream(),
                    file.getSize(),
                    file.getContentType(),
                    objectKey
            );
            return FileStorageInfo.builder()
                    .folderPath(objectKey)
                    .entityType(StoragePathUtils.getFolderByContentType(file.getContentType()))
                    .fileName(StoragePathUtils.parsePath(objectKey).fileName())
                    .originalFileName(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .build();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //мб переделать под SnowBall
    public List<FileStorageInfo> uploadBatch(
            List<MultipartFile> files,
            FileOwnerType ownerType,
            Long entityId
    ) {
        return files.stream()
                .map(file -> upload(file, ownerType, entityId))
                .toList();
    }
    void delete(String objectKey){
        try{
            storageRepository.delete(objectKey);
        }catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public FileStorageInfo replace(
            String folderPath,
            MultipartFile file
    ){
        PathComponents pathComponents = StoragePathUtils.parsePath(folderPath);
        FileStorageInfo info= upload(file,pathComponents.ownerType(), pathComponents.entityId());
        delete(folderPath);
        return info;
    }

    public String generateUrl(String path, boolean isPublic){
        return storageRepository.generateUrl(path,isPublic);
    }



}
