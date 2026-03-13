package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.AdvertisementFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdvertisementFileRepository extends JpaRepository<AdvertisementFileEntity, Long> {
}
