package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.CommentsEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdvertisementCommentsRepository extends CrudRepository<CommentsEntity,Long> {

}
