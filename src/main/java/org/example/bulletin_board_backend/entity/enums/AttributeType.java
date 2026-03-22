package org.example.bulletin_board_backend.entity.enums;

public enum AttributeType {
    SELECT, // цвет: красный, желтый, зеленый
    NUMBER; // RAM:4G

    public String getValue() {
        return this.name();
    }
}
