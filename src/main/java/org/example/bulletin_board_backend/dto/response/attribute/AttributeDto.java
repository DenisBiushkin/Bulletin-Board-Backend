package org.example.bulletin_board_backend.dto.response.attribute;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.attribute.AttributeConfig;
import org.example.bulletin_board_backend.entity.enums.AttributeType;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AttributeDto {
    private Long id;
    private String name;
    private String label;
    private AttributeType type;  // тип интерпретации JSON
    private AttributeConfig config;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}