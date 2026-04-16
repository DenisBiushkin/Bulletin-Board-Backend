package org.example.bulletin_board_backend.dto.request;

import lombok.Data;
import org.example.bulletin_board_backend.dto.request.attribute.AttributeFilterRequest;

import java.util.List;

@Data
public class AdvertisementSearchRequest {
    private Long categoryId;                    // опционально
    private List<AttributeFilterRequest> filters;
    private Integer page = 0;
    private Integer size = 20;
}