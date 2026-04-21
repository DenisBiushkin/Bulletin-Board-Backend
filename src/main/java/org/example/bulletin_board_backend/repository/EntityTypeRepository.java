package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.EntityTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntityTypeRepository extends JpaRepository<EntityTypeEntity, Long> {}
