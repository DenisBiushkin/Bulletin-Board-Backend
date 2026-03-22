package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.CategoryAttributeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryAttributeRepository extends JpaRepository<CategoryAttributeEntity,Long> {
}
