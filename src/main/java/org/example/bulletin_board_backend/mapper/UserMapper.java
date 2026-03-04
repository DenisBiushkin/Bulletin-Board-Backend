package org.example.bulletin_board_backend.mapper;

import org.example.bulletin_board_backend.dto.response.UserResponseDto;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.springframework.stereotype.Component;


@Component
public class UserMapper implements Mapper<UserEntity, UserResponseDto>{

    @Override
    public UserResponseDto toDto(UserEntity data) {
        UserResponseDto userResponseDto = UserResponseDto.builder()
                .id(data.getId())
                .username(data.getUsername())
                .email(data.getEmail())
                .role(data.getRole())
                .phoneNumber(data.getPhoneNumber())
                .createdAt(data.getCreatedAt())
                .lastSeenAt(data.getLastSeen())
                .build();
        return userResponseDto;
    }

    @Override
    public UserEntity toEntity(UserResponseDto data) {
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
