package org.example.bulletin_board_backend.service;


import org.example.bulletin_board_backend.dto.request.UserRequest;
import org.example.bulletin_board_backend.dto.response.UserDto;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.mapper.UserMapper;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public List<UserDto> getAll(){

        return userRepository.findAll().stream().map(userMapper::toDto).toList();
    }

    public Optional<UserDto> getById(Long id){
        return userRepository.findById(id).map(userMapper::toDto);
    }

    public UserDto create(UserRequest userRequest){
        UserEntity userEntity = UserEntity.builder()
                .username(userRequest.getUsername())
                .email(userRequest.getEmail())
                .role(userRequest.getRole())
                .passwordHash(userRequest.getPassword())
                .build();
        UserEntity updated = userRepository.save(userEntity);
        return userMapper.toDto(updated);
    }
}
