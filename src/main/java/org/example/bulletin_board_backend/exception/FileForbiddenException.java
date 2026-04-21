package org.example.bulletin_board_backend.exception;

public class FileForbiddenException extends ResourceAccessException {
    public FileForbiddenException(Long fileId) {
        super("У вас нет прав на управление файлом с ID: " + fileId);
    }
}