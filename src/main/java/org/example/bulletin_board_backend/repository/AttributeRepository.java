package org.example.bulletin_board_backend.repository;


import org.example.bulletin_board_backend.entity.AttributeEntity;
import org.example.bulletin_board_backend.entity.enums.AttributeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttributeRepository extends JpaRepository<AttributeEntity,Long> {
    boolean existsByName(String name);

    List<AttributeEntity> findAttributeEntitiesByAttributeType(AttributeType attributeType);
}
