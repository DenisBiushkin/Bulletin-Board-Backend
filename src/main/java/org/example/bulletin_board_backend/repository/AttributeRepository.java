package org.example.bulletin_board_backend.repository;


import org.example.bulletin_board_backend.entity.AttributeSchemaEntity;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttributeRepository extends JpaRepository<AttributeSchemaEntity,Long> {
    boolean existsByName(String name);

    List<AttributeSchemaEntity> findAttributeEntitiesByAttributeType(AttributeType attributeType);
}
