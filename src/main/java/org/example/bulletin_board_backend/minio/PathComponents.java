package org.example.bulletin_board_backend.minio;

public record PathComponents(
    String ownerType,
    Long entityId,
    String contentTypeFolder,
    String fileName
) {}