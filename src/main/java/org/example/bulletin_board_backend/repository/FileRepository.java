package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.AdvertisementFileEntity;
import org.example.bulletin_board_backend.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> {

}
