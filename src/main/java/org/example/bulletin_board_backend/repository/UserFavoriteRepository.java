package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.UserFavoriteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavoriteEntity, Long> {

//    //все избранные пользователя
//    List<UserFavoriteEntity> findAllByUserId(Long userId);
//
//    //добавлено ли конкретное объявление в избранное у пользователя
//    boolean existsByUserIdAndAdvertisementId(Long userId, Long advertisementId);
//
//    // Удалить конкретное объявление из избранного
//    void deleteByUserIdAndAdvertisementId(Long userId, Long advertisementId);
//
//    // Найти запись по пользователю и объявлению
//    // (если нужно получить ID записи или дату добавления)
//    Optional<UserFavoriteEntity> findByUserIdAndAdvertisementId(Long userId, Long advertisementId);
}