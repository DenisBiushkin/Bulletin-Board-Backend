package org.example.bulletin_board_backend.dto.request;

import lombok.Data;
import org.example.bulletin_board_backend.dto.request.attribute.AttributeFilterRequest;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AdvertisementSearchRequest {
    private String query;         // Поиск по названию (title)
    private BigDecimal minPrice;  // Минимальная цена
    private BigDecimal maxPrice;  // Максимальная цена
    private Long categoryId;//обязательно
    private List<AttributeFilterRequest> filters;//динамические фильтры могут быть null
    private Integer page = 0;//обязательно
    private Integer size = 20;//обязательно
}