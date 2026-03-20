package org.example.bulletin_board_backend.entity.enums;

public enum FileOwnerType {
    USER("user"),
    ADVERTISEMENT("advertisement"),
    COMMENTS("comments"),
    CHAT_MESSAGE("chat_message"),;

    private final String value;
    FileOwnerType(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }
}
