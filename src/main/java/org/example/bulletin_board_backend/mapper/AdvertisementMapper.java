package org.example.bulletin_board_backend.mapper;

import org.example.bulletin_board_backend.dto.response.advertisement.AdvertisementDto;
import org.example.bulletin_board_backend.dto.response.advertisement.ListingAdvertisementDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
public interface AdvertisementMapper {

    @Mapping(source = "category.id", target = "category")
    @Mapping(source = "viewsCount", target = "viewCount")
    AdvertisementDto toDto(AdvertisementEntity entity);

    @Mapping(source = "category", target = "category.id")
    AdvertisementEntity toEntity(AdvertisementDto dto);


    @Mapping(source = "id", target = "id")
    @Mapping(source = "title", target = "title")
    @Mapping(source = "price", target = "price")
    @Mapping(target = "currency",  ignore = true)

    // location → строка
    @Mapping(target = "location", ignore = true)

    // фото
    @Mapping(target = "mainPhotoUrl", ignore = true)

    // sellerInfo
    @Mapping(target = "sellerInfo", ignore = true)

    // атрибуты (только важные)
    @Mapping(target = "attributes", ignore = true)

    // статусы
    @Mapping(target = "promoted", expression = "java(mapPromoted(entity))")
    @Mapping(target = "favorite", expression = "java(false)") // зависит от пользователя
    @Mapping(target = "newe", expression = "java(mapIsNew(entity))")

    // createdAt
    @Mapping(source = "createdAt", target = "createdAt")
    ListingAdvertisementDto toListingDto(AdvertisementEntity entity);
    default boolean mapPromoted(AdvertisementEntity e) {
        return e.getCreatedAt().isAfter(LocalDateTime.now().minusHours(24));
    }

    default boolean mapIsNew(AdvertisementEntity e) {
        return e.getCreatedAt().isAfter(LocalDateTime.now().minusHours(3));
    }
}
