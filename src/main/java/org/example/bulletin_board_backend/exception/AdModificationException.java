package org.example.bulletin_board_backend.exception;

public class AdModificationException extends ResourceAccessException {
    public AdModificationException(Long adId) {
        super("Только владелец может редактировать объявление: " + adId);
    }
}