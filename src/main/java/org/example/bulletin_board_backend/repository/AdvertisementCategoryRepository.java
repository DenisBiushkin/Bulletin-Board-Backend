package org.example.bulletin_board_backend.repository;


import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.parser.Entity;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdvertisementCategoryRepository extends JpaRepository<CategoriesEntity, Long> {


    boolean existsByName(String name);


    @Query("select ct from CategoriesEntity ct join fetch ct.children ")
    Optional<CategoriesEntity> findByIdFetch(Long categoryId);

    //для крошек
    @Query("select ct from CategoriesEntity ct" +
            " where (ct.path Like CONCAT('%',  '.',:segment,'.', '%')) and ct.id<>:segment"
    )
    List<CategoriesEntity> findByPathContaining(@Param("segment") Long parentId);

    //для children
    @Query("select ct from CategoriesEntity ct" +
            " where (ct.path Like CONCAT('%',  '.',:segment,'.')) and ct.id<>:segment"
    )
    List<CategoriesEntity> findByPathLast(@Param("segment") Long parentId);


    //join fetch тут не прокатит(бд упадет раньше чем достанем данные)
    @Query("select ct from CategoriesEntity ct" +
            " where (ct.path Like CONCAT('.',:segment,'.%'))"
    )
    List<CategoriesEntity> findByPathFist(@Param("segment") Long parentId);

    boolean existsBySlug(String slug);
}
