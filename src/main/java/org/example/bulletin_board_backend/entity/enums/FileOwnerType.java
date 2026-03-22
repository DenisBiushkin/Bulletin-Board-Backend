package org.example.bulletin_board_backend.entity.enums;

import java.util.Arrays;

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
    public static FileOwnerType fromValue(String value) {
        return Arrays.stream(FileOwnerType.values())
                .filter(type -> type.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown file owner type: " + value));
    }
}
