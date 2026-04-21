package org.example.bulletin_board_backend.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.AdvertisementRequestDto;
import org.example.bulletin_board_backend.dto.response.advertisement.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.advertisement.ListingAdvertisementDto;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeValueResponse;
import org.example.bulletin_board_backend.dto.response.attribute.SimpleAttributeValueResponse;
import org.example.bulletin_board_backend.dto.response.file.FileResponseDto;
import org.example.bulletin_board_backend.dto.response.util.MetaResponseDto;
import org.example.bulletin_board_backend.dto.response.util.PagedResponseDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.entity.AdvertisementFileEntity;
import org.example.bulletin_board_backend.entity.FileMetaDataEntity;
import org.example.bulletin_board_backend.entity.enums.FileOwnerType;
import org.example.bulletin_board_backend.exception.FileForbiddenException;
import org.example.bulletin_board_backend.mapper.AdvertisementMapper;
import org.example.bulletin_board_backend.mapper.AttributeMapper;
import org.example.bulletin_board_backend.mapper.FileMapper;
import org.example.bulletin_board_backend.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvertisementService {
    //Service
    private final FileFacadeService fileFacadeService;
    private final AttributesValueService attributesValueService;

    //Repository
    private final AdvertisementRepository advertisementRepository;
    private final AdvertisementCategoryRepository  categoryRepository;
    private final FileMetaDataRepository fileMetaDataRepository;
    private final UserRepository userRepository;
    private final AdvertisementFileRepository advertisementFileRepository;

    //Mapper
    private final AdvertisementMapper advertisementMapper;
    private final FileMapper  fileMapper;
    private final AttributeMapper attributeMapper;


    //Только для авторизованных пользователей ADMIN USER
    @Transactional
    public AdvertisementDto create(
            AdvertisementRequestDto advRequestDto
    ){
        if(!categoryRepository.existsById(advRequestDto.getCategory_id())){
            throw new IllegalArgumentException("Category does not exist");
        }
        if (!userRepository.existsById(advRequestDto.getUser_id())) {
            throw new IllegalArgumentException("User does not exist");
        }
        AdvertisementEntity entity =  buildAdvertisementEntity(advRequestDto);
        var updatedEntity = advertisementRepository.saveAndFlush(entity);
        //TODO Сделать объявление Deactive
        //TODO Объявление должно уже БЫТЬ перед сохранением характеристик
        advertisementRepository.flush();
        attributesValueService.saveAttributes(
                updatedEntity.getId(),
                advRequestDto.getCategory_id(),
                advRequestDto.getAttributeValue()
                );
        //TODO Сделать объявление Active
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
    //релевантная выдача без сортировки
    //TODO Сделать релевантный алгоритм
    public PagedResponseDto<ListingAdvertisementDto> getPagedListAdvertisements(
            Integer offset,
            Integer limit
    ){
        Pageable pageable = PageRequest.of(offset, limit, Sort.by("id").ascending());
        Page<AdvertisementEntity> data =  advertisementRepository
                .findAll(pageable);

        List<ListingAdvertisementDto> list = data.map(advertisementMapper::toListingDto).toList();

        list.stream().peek(
                listingAdvertisementDto ->
                        listingAdvertisementDto.setAttributes(
                                getTopFiveAttributes(listingAdvertisementDto.getId())
                        )
        ).toList();
       // List<FileResponseDto> listFiles = getFilesAdvertisementById();
        var meta = MetaResponseDto.builder()
                .total((long) list.size())
                .offest((long)offset)
                .limit((long)limit)
                .build();


        return new  PagedResponseDto<>(list, meta);
    }

    public List<ListingAdvertisementDto> getListAdvertisementsByIds(
            List<Long> adIds
    ){
        List<AdvertisementEntity> data = advertisementRepository.findAllById(adIds);

        List<ListingAdvertisementDto> list = data.stream().map(advertisementMapper::toListingDto).toList();

        list.stream().peek(
                listingAdvertisementDto ->
                        listingAdvertisementDto.setAttributes(
                                getTopFiveAttributes(listingAdvertisementDto.getId())
                        )
        ).toList();

        return list;
    }

    public List<SimpleAttributeValueResponse> getTopFiveAttributes(Long adId) {
        return Optional.ofNullable(attributesValueService.getAttributeValueByAdvertisementId(adId))
                .orElseGet(Collections::emptyList).stream()
                .sorted(Comparator.comparing(AttributeValueResponse::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(5)
                .map(attributeMapper::toSimpleResponse)
                .toList();
    }


    @Transactional
    protected List<FileResponseDto> getFilesAdvertisementById(
            Long advertisementId
    ){
        List<AdvertisementFileEntity> communications=  advertisementFileRepository.findAllByAdvertisementId(advertisementId);
        List<Long> file_ids= communications.stream()
                .map(AdvertisementFileEntity::getId)
                .toList();
        return fileMetaDataRepository.findAllById(file_ids).stream().map(fileMapper::toDto).toList();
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
            List<MultipartFile> files
    ) {
        log.info("Adding files to advertisement userId:{} , advertisementId:{}",userId,advertisementId);
        //Given-> Пользователь аутентифицирован(владелец объявы)
        //существует ли обьявление
        AdvertisementEntity advertisementEntity=advertisementRepository.findById(advertisementId)
                .orElseThrow(()-> new RuntimeException("Advertisement not found"));
        //Сохраняем се файлы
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
        //TODO можно получить только Id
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

    //TODO ради христа я обещаю это изменить
    //TODO не обновляет position
    //TODO очень долгий запрос
    @Transactional
    public void updateFilesAdvertisementId(
            Long userId,
            Long advertisementId,
            List<Long> existingFileIds,
            List<MultipartFile> newFiles
    ) {
        AdvertisementEntity advertisementEntity = existAdvertisement(advertisementId);
        //
        List<AdvertisementFileEntity> advertFileEntities = advertisementFileRepository
                .findAllByAdvertisementId(advertisementId);
        //Валидация
        advertFileEntities.stream()
                .map(AdvertisementFileEntity::getFile)
                .forEach(file -> {if (!file.getOwner().getId().equals(userId)) {throw new FileForbiddenException(file.getId());}});

        // Удаление: те, что есть в БД, но их ID нет в списке "оставить"
        List<AdvertisementFileEntity> toRemove = advertFileEntities.stream()
                .filter(
                        entity ->
                                !existingFileIds.contains(entity.getFile().getId()))
                .toList();

        log.info("Remove files:{}",toRemove);

        fileFacadeService.deleteAllByIds(
                toRemove.stream()
                        .map(it -> it.getFile().getId())
                        .toList()
        );
        advertisementFileRepository.deleteAll(toRemove);

        if (newFiles != null && !newFiles.isEmpty()) {
            addFilesToAdvertisement((Long) userId,(Long) advertisementId,newFiles);
        }

        log.info("Галерея объявления {} синхронизирована. Удалено: {}, Добавлено новых: {}",
                advertisementId, toRemove.size(), (newFiles != null ? newFiles.size() : 0));

    }

    public void updateFilesPositionsAdvertisement(
            Long userId,
            Long advertisementId,
            List<Integer> positionsId
    ) {
        AdvertisementEntity advertisementEntity=existAdvertisement(advertisementId);

        //TODO можно получить только Id
        List<AdvertisementFileEntity> advertFileEntities=advertisementFileRepository
                .findAllByAdvertisementId(advertisementId);

        //достаточно так то 1 только проверить
        advertFileEntities.stream()
                .map(AdvertisementFileEntity::getFile)
                .forEach(file -> {
                    if (!file.getOwner().getId().equals(userId)) {
                        throw new FileForbiddenException(file.getId());
                    }
                });

        List<Integer> currentPositions = advertFileEntities.stream()
                .map(AdvertisementFileEntity::getPosition)
                .toList();

        checkValidAdvertisementPositions(positionsId, currentPositions);

        for (int i = 0; i < advertFileEntities.size(); i++) {
            try {
                advertFileEntities.get(i).setPosition(positionsId.get(i));
            }catch (Exception e){
                throw  new RuntimeException("Не удалось смапить id:(");
            }
        }
        advertisementFileRepository.saveAll(advertFileEntities);
        log.info("Updated advertisement files Positions:{}",positionsId);
    }

    private void checkValidAdvertisementPositions(
            List<Integer> newPositionsId,
            List<Integer> currentPositionsId
    ){
        if(newPositionsId.size()!=currentPositionsId.size()){
            throw new RuntimeException("New positions and current positions don't match");
        }
        if(newPositionsId.equals(currentPositionsId)){
            throw new RuntimeException("New positions and current positions don't match");
        }
    }

    private AdvertisementEntity existAdvertisement(Long advertisementId){
        return advertisementRepository.findById(advertisementId)
                .orElseThrow(()-> new RuntimeException("Advertisement not found"));
    }
}
