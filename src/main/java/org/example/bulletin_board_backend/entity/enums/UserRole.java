package org.example.bulletin_board_backend.entity.enums;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;

public enum  UserRole implements GrantedAuthority {
    USER,
    ADMIN;


    @Override
    public String getAuthority() {
        // Добавляем префикс ROLE_, чтобы методы .hasRole("USER") работали корректно
        return "ROLE_" + name();
    }
}
