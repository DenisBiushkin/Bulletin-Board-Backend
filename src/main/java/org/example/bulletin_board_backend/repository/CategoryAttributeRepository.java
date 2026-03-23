package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.CategoryAttributeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryAttributeRepository extends JpaRepository<CategoryAttributeEntity,Long> {

    @Query(value = "select count(attribute_id)>0 from bulletin_board.categories_attributes where attribute_id=:attributeId",nativeQuery = true)
    boolean existsByAttributeId(Long attributeId);
}
