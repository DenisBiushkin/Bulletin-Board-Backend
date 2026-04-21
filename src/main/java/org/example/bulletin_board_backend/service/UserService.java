package org.example.bulletin_board_backend.service;


import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.dto.request.UserRequest;
import org.example.bulletin_board_backend.dto.response.UserResponseDto;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.mapper.UserMapper;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
//DaoAuthenticationProvider
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public List<UserResponseDto> getAll(){

        return userRepository.findAll().stream().map(userMapper::toDto).toList();
    }

    public Optional<UserResponseDto> getById(Long id){
        return userRepository.findById(id).map(userMapper::toDto);
    }

    public UserResponseDto create(UserRequest userRequest){
        UserEntity userEntity = UserEntity.builder()
                .username(userRequest.getUsername())
                .email(userRequest.getEmail())
                .role(userRequest.getRole())
                .passwordHash(userRequest.getPassword())
                .build();
        UserEntity updated = userRepository.save(userEntity);
        log.info("User created successfully: userId={}, Username={}",updated.getId(),updated.getUsername());
        return userMapper.toDto(updated);
    }

    //Bad Bad Practice --> Change DDL
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserEntity> userList=userRepository.getUserEntityByUsername(username);

        if (userList.isEmpty()){
            throw new UsernameNotFoundException("User "+username+ " not found ");
        }
        if (userList.size()>1){
            throw new RuntimeException("More than one user found with Name:"+username);
        }
        UserEntity userEntity = userList.getFirst();

        User userDetails = (User) User.builder()
                .username(userEntity.getUsername())
                .password(userEntity.getPasswordHash())
                .authorities(Collections.singleton(userEntity.getRole()))
                .build();
        return userDetails;
    }

    public Long findIdByKeycloakId(String keycloakId) {
        //TODO должно быть одно значение
        List<UserEntity> userEntities = userRepository.findByKeycloakId(keycloakId);
        if (userEntities.isEmpty()){
            throw new UsernameNotFoundException("User by JWT not found");
        }
        var user = userEntities.stream().findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("User by JWT not found"));

        return user.getId();
    }
}
