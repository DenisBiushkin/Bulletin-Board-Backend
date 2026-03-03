package org.example.bulletin_board_backend.service;


import org.example.bulletin_board_backend.dto.request.UserRequest;
import org.example.bulletin_board_backend.dto.response.UserDto;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.mapper.UserMapper;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
//DaoAuthenticationProvider
public class UserService implements UserDetailsService {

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
}
