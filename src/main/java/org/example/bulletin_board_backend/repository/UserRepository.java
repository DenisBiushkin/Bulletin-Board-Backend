package org.example.bulletin_board_backend.repository;

import org.apache.catalina.User;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<UserEntity,Long> {


    public Optional<UserEntity> findById(Long id);

    List<UserEntity> getUserEntityByUsername(String username);

    Optional<UserEntity> findByUsername(String username);

    List<UserEntity> findByKeycloakId(String keycloakId);
}
