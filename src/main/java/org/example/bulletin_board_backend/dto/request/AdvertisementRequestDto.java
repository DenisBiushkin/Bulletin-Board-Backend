package org.example.bulletin_board_backend.dto.request;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdvertisementRequestDto {

    @NotNull
    @Min(value = 0)
    private Long user_id;
    @NotNull
    @Min(value = 0)
    private Long category_id;
    @NotNull
    @NotBlank
    private String title;
    @NotNull
    @Min(value = 0)
    private BigDecimal price;

    private String description;
}
