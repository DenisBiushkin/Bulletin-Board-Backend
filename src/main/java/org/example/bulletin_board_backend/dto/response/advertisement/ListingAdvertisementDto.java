package org.example.bulletin_board_backend.dto.response.advertisement;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.dto.response.attribute.SimpleAttributeValueResponse;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
//Объявление для ленты(карточки)
public class ListingAdvertisementDto {
    private Long id;
    private String title;
    private Long price;
    private String currency;

    private String location;
    // Статусы
    private boolean promoted;// на столько свежее что завтрашнее <24ч
    private boolean favorite;
    private boolean newe;
    private String mainPhotoUrl;
    // Инфа о барыге
    private ShortSellerInfo sellerInfo;
    private List<SimpleAttributeValueResponse> attributes; //мб только если важное отважное пару штук
    private LocalDateTime createdAt;
}
