package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.AdvertisementFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdvertisementFileRepository extends JpaRepository<AdvertisementFileEntity, Long> {

    @Query("SELECT af FROM AdvertisementFileEntity af " +
            "JOIN FETCH af.file " +
            "WHERE af.advertisement.id = :advertisementId " +
            "ORDER BY af.position ASC")
    List<AdvertisementFileEntity> findAllByAdvertisementId(
            @Param("advertisementId") Long advertisementId);


}
