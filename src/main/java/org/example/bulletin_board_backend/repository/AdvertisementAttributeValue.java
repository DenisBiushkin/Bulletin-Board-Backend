package org.example.bulletin_board_backend.repository;


import org.example.bulletin_board_backend.entity.AdAttributeValueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdvertisementAttributeValue
        extends JpaRepository<AdAttributeValueEntity,Long> {


    List<AdvertisementAttributeValue> findByAdvertisement_Id(Long advertisementId);

    @Query("SELECT v FROM AdAttributeValueEntity v " +
            "JOIN FETCH v.attributeSchema " +
            "LEFT JOIN FETCH v.dictionaryEntry " +
            "WHERE v.advertisement.id = :adId")
    List<AdAttributeValueEntity> findByAdvertisementIdWithSchemasAndDictionary(@Param("adId") Long adId);
}
