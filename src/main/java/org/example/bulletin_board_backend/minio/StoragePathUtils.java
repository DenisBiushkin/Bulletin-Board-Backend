package org.example.bulletin_board_backend.minio;

import lombok.experimental.UtilityClass;
import org.example.bulletin_board_backend.entity.enums.FileOwnerType;
import org.example.bulletin_board_backend.entity.enums.FileType;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@UtilityClass
public class StoragePathUtils {

    /**
     * Генерирует путь вида: тип_сущности/id_сущности/тип_контента/uuid.ext
     */
    public static String generatePath(FileOwnerType fileOwnerType, Long entityId, MultipartFile file) {
        String contentTypeFolder = getFolderByContentType(file.getContentType()).getFolder();
        String extension = getFileExtension(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + extension;

       return String.format("%s/%s/%s/%s",
                fileOwnerType.getValue(),
                entityId, 
                contentTypeFolder, 
                fileName);
    }

    public static FileType getFolderByContentType(String contentType) {
        if (contentType == null) return FileType.OTHER;
        if (contentType.startsWith("image")) return FileType.IMAGE;
        if (contentType.startsWith("video")) return FileType.VIDEO;
        if (contentType.startsWith("audio")) return FileType.AUDIO;
        return FileType.DOCUMENT;
    }
    //"Гениально"(нет)
    public static PathComponents parsePath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be empty");
        }
        String[] parts = path.split("/");
        //путь соответствует формату (минимум 4 части)
        if (parts.length < 4) {
            throw new IllegalArgumentException("Invalid path format. Expected: owner/id/folder/filename");
        }
        try {
            return new PathComponents(
                    FileOwnerType.fromValue(parts[0]),                 // fileOwnerType
                    Long.parseLong(parts[1]), // entityId
                    parts[2],                 // contentTypeFolder
                    parts[3]                  // fileName (UUID + ext)
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid entityId in path: " + parts[1], e);
        }
    }

    private static String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf("."));
    }
}