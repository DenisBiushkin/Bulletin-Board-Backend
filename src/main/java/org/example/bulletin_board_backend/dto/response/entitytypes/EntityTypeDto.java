package org.example.bulletin_board_backend.dto.response.entitytypes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntityTypeDto {
    private Long id;
    private String name;
}
