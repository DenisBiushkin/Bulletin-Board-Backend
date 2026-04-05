package org.example.bulletin_board_backend.dto.response.dictionary;

import org.example.bulletin_board_backend.entity.enums.DictionaryType;

import java.time.LocalDateTime;

public record DictionaryAdminResponse(
    Long id,
    String path,
    String name,
    DictionaryType type,
    Long parentId,
    LocalDateTime createdAt
) {}