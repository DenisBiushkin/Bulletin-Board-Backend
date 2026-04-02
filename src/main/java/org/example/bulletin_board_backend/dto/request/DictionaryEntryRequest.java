package org.example.bulletin_board_backend.dto.request;

import org.example.bulletin_board_backend.entity.enums.DictionaryType;

public record DictionaryEntryRequest(
    String name,
    DictionaryType type,
    Long parentId
) {}