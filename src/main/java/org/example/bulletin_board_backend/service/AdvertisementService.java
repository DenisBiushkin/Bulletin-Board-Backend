package org.example.bulletin_board_backend.service;


import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.AdvertisementRequestDto;
import org.example.bulletin_board_backend.dto.response.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.FileDto;
import org.example.bulletin_board_backend.dto.response.MetaResponseDto;
import org.example.bulletin_board_backend.dto.response.PagedResponseDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.entity.FileEntity;
import org.example.bulletin_board_backend.entity.enums.FileType;
import org.example.bulletin_board_backend.exception.FileCountException;
import org.example.bulletin_board_backend.exception.FileTypeException;
import org.example.bulletin_board_backend.mapper.AdvertisementMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.example.bulletin_board_backend.repository.AdvertisementRepository;
import org.example.bulletin_board_backend.repository.FileRepository;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvertisementService {

    private final AdvertisementRepository advertisementRepository;
    private final AdvertisementCategoryRepository  categoryRepository;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    private final AdvertisementMapper advertisementMapper;


    //Только для авторизованных пользователей ADMIN USER
    @Transactional
    public AdvertisementDto create(
            AdvertisementRequestDto advertisementRequestDto
    ){
        if(!categoryRepository.existsById(advertisementRequestDto.getCategory_id())){
            throw new IllegalArgumentException("Category does not exist");
        }
        if (!userRepository.existsById(advertisementRequestDto.getUser_id())) {
            throw new IllegalArgumentException("User does not exist");
        }
        AdvertisementEntity entity =  buildAdvertisementEntity(advertisementRequestDto);
        var updatedEntity = advertisementRepository.save(entity);
        return advertisementMapper.toDto(updatedEntity);
    }


    //переделать MapStruct и вынести логику
    private AdvertisementEntity buildAdvertisementEntity(
            AdvertisementRequestDto obj
    ){
        return AdvertisementEntity.builder()
                .user(userRepository.findById(obj.getUser_id()).get())
                .category(categoryRepository.findById(obj.getCategory_id()).get())
                .price(obj.getPrice())
                .title(obj.getTitle())
                .description(obj.getDescription())
                .build();
    }

    //переделать
    public PagedResponseDto<AdvertisementDto> getPagedListAdvertisements(
            Integer offset,
            Integer limit
    ){
        Pageable pageable = PageRequest.of(offset, limit, Sort.by("id").ascending());
        Page<AdvertisementEntity> data =  advertisementRepository.findAll(pageable);
        var list = data.map(advertisementMapper::toDto).toList();
        var meta = MetaResponseDto.builder()
                .total((long) list.size())
                .offest((long)offset)
                .limit((long)limit)
                .build();
        return new  PagedResponseDto<>(list, meta);
    }

    public AdvertisementDto getAdvertisementById(Long id){
        var advertisementEntity = advertisementRepository.findById(id).orElseThrow(
                ()-> new RuntimeException("Advertisement not found")
        );
        return advertisementMapper.toDto(advertisementEntity);
    }

    @Transactional
    public List<FileDto> addFilesToAdvertisement(
            long userId,
            long advertisementId,
            List<MultipartFile> files) {
        //Given-> Пользователь аутентифицирован

        FileEntity fileEntity = FileEntity.builder()
                .fileName("test")
                .originalName("test_original")
                .mimeType("image/png")
                .entityType(FileType.IMAGE)
                .url("https://example.com")
                .size(2000L)
                .owner(userRepository.findById(2L).get())
                .build();
        fileRepository.save(fileEntity);
        //файлов не больше 10 и не более 1 видео
       // validateFiles(files);

        //проверка что обьявление существует

        //Проверка что добавляет тот кто создал объявление

        //добавляем файлы в S3

        //сохраняем ссылки в Postgres и делаем advertisement ACTIVE

        return List.of(FileDto.builder().build());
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
