package org.example.bulletin_board_backend.mapper;

import org.example.bulletin_board_backend.dto.response.UserDto;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.springframework.stereotype.Component;


@Component
public class UserMapper implements Mapper<UserEntity, UserDto>{

    @Override
    public UserDto toDto(UserEntity data) {
        UserDto userDto = UserDto.builder()
                .id(data.getId())
                .username(data.getUsername())
                .email(data.getEmail())
                .role(data.getRole())
                .phoneNumber(data.getPhoneNumber())
                .createdAt(data.getCreatedAt())
                .lastSeenAt(data.getLastSeen())
                .build();
        return userDto;
    }

    @Override
    public UserEntity toEntity(UserDto data) {
        UserEntity userEntity = UserEntity.builder()
                .id(data.getId())
                .username(data.getUsername())
                .email(data.getEmail())
                .role(data.getRole())
                .phoneNumber(data.getPhoneNumber())
                .createdAt(data.getCreatedAt())
                .build();
        return userEntity;
    }
}
