package org.example.bulletin_board_backend.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.AdvertisementRequestDto;
import org.example.bulletin_board_backend.dto.response.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.FileResponseDto;
import org.example.bulletin_board_backend.dto.response.MetaResponseDto;
import org.example.bulletin_board_backend.dto.response.PagedResponseDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.entity.AdvertisementFileEntity;
import org.example.bulletin_board_backend.entity.FileMetaDataEntity;
import org.example.bulletin_board_backend.entity.enums.FileOwnerType;
import org.example.bulletin_board_backend.entity.enums.FileType;
import org.example.bulletin_board_backend.mapper.AdvertisementMapper;
import org.example.bulletin_board_backend.mapper.FileMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.example.bulletin_board_backend.repository.AdvertisementFileRepository;
import org.example.bulletin_board_backend.repository.AdvertisementRepository;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvertisementService {

    private final AdvertisementRepository advertisementRepository;
    private final AdvertisementCategoryRepository  categoryRepository;
    private final FileFacadeService fileFacadeService;
    private final UserRepository userRepository;
    private final AdvertisementFileRepository advertisementFileRepository;

    private final AdvertisementMapper advertisementMapper;
    private final FileMapper  fileMapper;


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
    public List<FileResponseDto> addFilesToAdvertisement(
            long userId,
            long advertisementId,
            List<MultipartFile> files) {
        log.info("Adding files to advertisement userId:{} , advertisementId:{}",userId,advertisementId);
        //Given-> Пользователь аутентифицирован(владелец объявы)

        //существует ли обьявление
        AdvertisementEntity advertisementEntity=advertisementRepository.findById(advertisementId)
                .orElseThrow(()-> new RuntimeException("Advertisement not found"));

        //Сохраняем все файлы
        List<FileMetaDataEntity> fileMetaDataEntity=fileFacadeService
                .uploadMultipleFilesAndGetEntities(files, FileOwnerType.ADVERTISEMENT,
                        advertisementId,userId);

        //в многопоточной среде без использования тяжелых блокировок
        AtomicInteger index = new AtomicInteger(1);
        List<AdvertisementFileEntity> advertisementFileEntity=fileMetaDataEntity.stream().map(
            fileEntity ->{
                return AdvertisementFileEntity.builder()
                        .file(fileEntity)
                        .advertisement(advertisementEntity)
                        .position(index.getAndIncrement())
                        .build();
            }
        ).toList();
        //Связываем 2 таблицы
        advertisementFileRepository.saveAll(advertisementFileEntity);
        log.info("Added files to advertisementId:{}",advertisementId);
        return fileMetaDataEntity.stream().map(fileMapper::toDto).toList();
    }


    @Transactional
    public void deleteAllFilesAdvertisementId(Long advertisementId){
        log.info("Deleting files from advertisementId:{}",advertisementId);
        //существует ли обьявление
        AdvertisementEntity advertisementEntity=advertisementRepository.findById(advertisementId)
                .orElseThrow(()-> new RuntimeException("Advertisement not found"));

        //можно получить только Id
        List<AdvertisementFileEntity> advertFileEntities=advertisementFileRepository
                .findAllByAdvertisementId(advertisementId);


        fileFacadeService.deleteAllByIds(
                advertFileEntities.stream()
                        .map(it -> it.getFile().getId())
                        .toList()
        );
        advertisementFileRepository.deleteAll(advertFileEntities);

        log.info("Deleted files from advertisementId:{}",advertisementId);
    }

}
