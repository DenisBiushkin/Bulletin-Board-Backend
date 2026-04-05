package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.response.advertisement.AdvertisementDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.springframework.stereotype.Component;

@Component
public class AdvertisementMapper implements Mapper<AdvertisementEntity, AdvertisementDto> {

    @Override
    public AdvertisementDto toDto(AdvertisementEntity data) {
        return AdvertisementDto.builder()
                .id(data.getId())
                .title(data.getTitle())
                .category(data.getCategory().getId())
                .description(data.getDescription())
                .price(data.getPrice())
                .status(data.getStatus())
                .viewCount(data.getViewsCount())
                .createdAt(data.getCreatedAt())
                .updatedAt(data.getUpdatedAt())
                .build();
    }


    @Override
    public AdvertisementEntity toEntity(AdvertisementDto data) {
        throw new IllegalArgumentException("Допиши метод болван");
    }
}
