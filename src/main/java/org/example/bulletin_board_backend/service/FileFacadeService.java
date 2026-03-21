package org.example.bulletin_board_backend.service;
import jakarta.persistence.metamodel.EntityType;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.bulletin_board_backend.dto.response.FileMetadataResponse;
import org.example.bulletin_board_backend.dto.response.FileResponseDto;
import org.example.bulletin_board_backend.entity.FileMetaDataEntity;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.entity.enums.FileOwnerType;
import org.example.bulletin_board_backend.exception.FileCountException;
import org.example.bulletin_board_backend.exception.FileForbiddenException;
import org.example.bulletin_board_backend.exception.FileTypeException;
import org.example.bulletin_board_backend.exception.ResourceAccessException;
import org.example.bulletin_board_backend.mapper.FileMapper;
import org.example.bulletin_board_backend.minio.FileStorageInfo;
import org.example.bulletin_board_backend.repository.FileMetaDataRepository;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


//запись
//хочу передать (Multipart,id сущности(неважно какой)//не сущности а пользователя(владельца), и к кому относиться сущность) в любом сервисе
//FileFacade -мб запихать все в один из нижних сервисов????
//под капотом должен сгенериться path (EntityOwner+id+fileType+uuid.()) ->Storage Service возврат Path
//FileMetaData берет Path(не привязан к бизнес логике) и сохраняет её с EntityOwner и createdId= id владельца -> FileMetadaService

//чтение
//входные данные (id из fileMetadata) проверка на уровень доступа должна быть в других сервисах
//получить данные из FileMetaData
//на основе EntityOwner сущности сгенерировать соответствующий pre signed url(expire всм)
@Slf4j
@Service
@RequiredArgsConstructor
public class FileFacadeService {

    private final StorageService storageService;
    private final FileMetaDataService fileMetaDataService;

    private final FileMetaDataRepository fileMetaDataRepository;
    private final UserRepository userRepository;

    private final FileMapper fileMapper;

    //метод подразумевает что fileOwnerId и createdId валидны
    public FileResponseDto uploadFile(
            MultipartFile file,
            FileOwnerType fileOwnerType,
            Long fileOwnerId,
            Long createdId
    ){
        //validate
        validateFiles(List.of(file));
        //существует ли пользователь
        UserEntity owner=existFileCreator(createdId);
        //сохраняем в Minio
        FileStorageInfo fileStorageInfo = storageService.upload(file,fileOwnerType,fileOwnerId);

        //сохраняем в Postgres
        FileMetadataResponse metadataResponse= fileMetaDataService.upload(fileStorageInfo,createdId);
        return FileResponseDto.builder()
                .id(metadataResponse.getId())
                .fileName(metadataResponse.getFileName())
                .url(storageService.generateUrl(metadataResponse.getFolderPath(),true))
                .createdAt(metadataResponse.getCreatedAt())
                .createdBy(metadataResponse.getCreatedBy())
                .build();
    }

    @Transactional
    public List<FileMetaDataEntity> uploadMultipleFilesAndGetEntities(
            List<MultipartFile> files,
            FileOwnerType fileOwnerType,
            Long fileOwnerId,//сущность которая сохраняет
            Long createdId//кто сохранил
    ){
        log.info("Начало сохранения файлов");
        //validate
        validateFiles(files);
        //существует ли пользователь
        UserEntity owner=existFileCreator(createdId);
        //save Minio
        log.info("Сохранение в MinIO entityId:{}",fileOwnerId);
        List<FileStorageInfo> fileStorageInfo = storageService
                .uploadBatch(files,fileOwnerType,fileOwnerId);
        //Map to Entity
        List<FileMetaDataEntity> listEntity =fileStorageInfo.stream()
                .map(fileMapper::toEntity)
                .peek(entity -> entity.setOwner(owner))
                .toList();
        //save Postgres
        //Переделать под Batch
        var result= fileMetaDataRepository.saveAll(listEntity);
        log.info("Файлы успешно сохранены");
        return result;
    }

    @Transactional
    public List<FileResponseDto> uploadMultipleFilesAndGetDtos(
            List<MultipartFile> files,
            FileOwnerType fileOwnerType,
            Long fileOwnerId,//сущность которая сохраняет
            Long createdId//кто сохранил
    ){
       return uploadMultipleFilesAndGetEntities(files,fileOwnerType,fileOwnerId,createdId).stream()
                .map(fileMapper::toDto).toList();
    }

    public FileMetaDataEntity replaceFileAndGetEntity(
            Long fileId,
            Long createdId,//кто меняет
            MultipartFile newFile
    ){
        FileMetaDataEntity fileMetaDataEntity =fileMetaDataRepository.findById(fileId).orElseThrow(
                ()->new IllegalArgumentException("Данного файла не существует")
        );
        //только создатель может менять
        checkOwnership(fileMetaDataEntity, createdId);
        //check
        validateFiles(List.of(newFile));
        //перезапись и удаление
        FileStorageInfo newStorageInfo=storageService
                .replace(fileMetaDataEntity.getFolderPath(),newFile);

        //Обновляем в Postgres
        fileMetaDataEntity.setFileName(newStorageInfo.getFileName());
        fileMetaDataEntity.setOriginalName(newStorageInfo.getOriginalFileName());
        fileMetaDataEntity.setSize(newStorageInfo.getSize());
        fileMetaDataEntity.setMimeType(newStorageInfo.getContentType());
        fileMetaDataEntity.setFolderPath(newStorageInfo.getFolderPath());

        FileMetaDataEntity updated = fileMetaDataRepository.save(fileMetaDataEntity);
        return updated;
    }

//    public List<FileMetaDataEntity> replaceFilesAndGetEntities(
//            Long createdId,//кто меняет
//            Map<file>
//    ){
//
//    }

    private void checkOwnership(FileMetaDataEntity fileMetaDataEntity, Long createdId) {
        if (!fileMetaDataEntity.getOwner().getId().equals(createdId)) {
            //Не создатель не может редактировать файл
            throw new FileForbiddenException(createdId);
        }
    }

    @Transactional
    public void deleteFileById(Long fileId){
        log.info("Delete file id :{}",fileId);
        FileMetaDataEntity entity =fileMetaDataRepository.findById(fileId).orElseThrow(
                ()->new IllegalArgumentException("Данного файла не существует")
        );
        storageService.delete(entity.getFolderPath());

        //EntityType!=ADVERTISEMENT
        if (false){
            fileMetaDataRepository.delete(entity);
        }
    }

    @Transactional
    //обернуть потом в Batch
    public void deleteAllByIds(List<Long> fileIds){
        fileIds.forEach(this::deleteFileById);
    }

    private UserEntity existFileCreator(Long createdId) {
        return userRepository.findById(createdId).orElseThrow(
                ()->  new RuntimeException("Данного пользователя не существует")
        );
    }

    private void validateFiles(List<MultipartFile> files){
        if (files.isEmpty()){
            throw new FileCountException("No files to upload");
        }
        if (files.size() > 10){
            throw new FileCountException("Too many files to upload");
        }
        long videoCount = files.stream()
                .map(MultipartFile::getContentType)
                .peek(type -> {
                    if (type == null || (!type.startsWith("image/") && !type.startsWith("video/"))) {
                        throw new FileTypeException("Only image and video files are allowed");
                    }
                })
                .filter(type -> type.startsWith("video/"))
                .count();

        if (videoCount > 1) {
            throw new FileTypeException("Only one video is allowed");
        }
    }

}
