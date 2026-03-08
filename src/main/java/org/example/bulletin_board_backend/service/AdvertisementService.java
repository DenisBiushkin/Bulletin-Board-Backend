package org.example.bulletin_board_backend.service;


import jakarta.transaction.Transactional;
import org.example.bulletin_board_backend.dto.request.AdvertisementRequestDto;
import org.example.bulletin_board_backend.dto.response.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.MetaResponseDto;
import org.example.bulletin_board_backend.dto.response.PagedResponseDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.mapper.AdvertisementMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.example.bulletin_board_backend.repository.AdvertisementRepository;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class AdvertisementService {

    private AdvertisementRepository advertisementRepository;

    private AdvertisementCategoryRepository  categoryRepository;
    private AdvertisementMapper advertisementMapper;

    private UserRepository userRepository;

    public AdvertisementService(
            AdvertisementRepository advertisementRepository,
            AdvertisementCategoryRepository categoryRepository,
            UserRepository userRepository,
            AdvertisementMapper advertisementMapper
    ) {
        this.advertisementRepository = advertisementRepository;
        this.advertisementMapper = advertisementMapper;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;

    }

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
}
