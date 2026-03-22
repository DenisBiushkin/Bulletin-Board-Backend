package org.example.bulletin_board_backend.repository;


import org.example.bulletin_board_backend.entity.AttributeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttributeRepository extends JpaRepository<AttributeEntity,Long> {
}
