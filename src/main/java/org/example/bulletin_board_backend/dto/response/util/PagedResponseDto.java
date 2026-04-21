package org.example.bulletin_board_backend.dto.response.util;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PagedResponseDto <T>{

    private List<T> items;

    private MetaResponseDto meta;

}
