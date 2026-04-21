package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.response.file.FileResponseDto;
import org.example.bulletin_board_backend.entity.FileMetaDataEntity;
import org.example.bulletin_board_backend.entity.enums.FileType;
import org.example.bulletin_board_backend.minio.FileStorageInfo;
import org.example.bulletin_board_backend.service.StorageService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public abstract class FileMapper {
    @Autowired
    protected StorageService storageService;

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "mimeType", source = "contentType")
    @Mapping(target = "originalName", source = "originalFileName")
    @Mapping(target = "folderPath", source = "folderPath") // url в БД = folderPath в Info
    public abstract FileMetaDataEntity toEntity(FileStorageInfo info);

    public abstract List<FileMetaDataEntity> toEntityList(List<FileStorageInfo> infoList);


    @Mapping(target = "createdBy", source = "owner.id")
    @Mapping(target = "url", ignore = true) // Будем заполнять вручную через Utility
    public abstract FileResponseDto toRawDto(FileMetaDataEntity entity);
    public FileResponseDto toDto(FileMetaDataEntity entity) {
        if (entity == null) return null;

        FileResponseDto dto = toRawDto(entity);

        // Генерируем временную ссылку
        //TODO изменить
        String signedUrl = storageService.generateUrl(
                entity.getFolderPath(),
                entity.getEntityType() == FileType.IMAGE // Пример логики публичности
        );

        dto.setUrl(signedUrl);
        return dto;
    }
}
