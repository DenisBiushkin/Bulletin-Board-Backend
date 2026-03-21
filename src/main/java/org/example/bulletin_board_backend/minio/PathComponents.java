package org.example.bulletin_board_backend.minio;

import org.example.bulletin_board_backend.entity.enums.FileOwnerType;

public record PathComponents(
    FileOwnerType ownerType,
    Long entityId,
    String contentTypeFolder,
    String fileName
) {}