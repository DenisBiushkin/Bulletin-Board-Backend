package org.example.bulletin_board_backend.dto.response.dictionary;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DictionaryResponseDto {
        private Long id;
        private Long entityTypeId;
        private String path;
        private String name;
        private String type;

}
