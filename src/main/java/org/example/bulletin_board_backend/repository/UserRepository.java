package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestMapping;


@Repository
public interface UserRepository extends JpaRepository<UserEntity,Long> {

}
