package org.example.bulletin_board_backend.dto.response.util;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MetaResponseDto {
    private Long limit;
    private Long offest;
    private Long total;
}
