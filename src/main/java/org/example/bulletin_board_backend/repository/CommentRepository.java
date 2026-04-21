package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.CommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<CommentEntity, Long> {
    
    // Получить все комментарии к конкретному объявлению
    List<CommentEntity> findAllByAdvertisementIdOrderByCreatedAtDesc(Long advertisementId);
    
    // Найти все комментарии конкретного пользователя
    List<CommentEntity> findAllByUserId(Long userId);
}