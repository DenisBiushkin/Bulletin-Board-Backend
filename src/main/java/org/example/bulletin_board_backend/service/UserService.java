package org.example.bulletin_board_backend.service;


import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public List<UserEntity> getAll(){
        return userRepository.findAll();
    }
}
