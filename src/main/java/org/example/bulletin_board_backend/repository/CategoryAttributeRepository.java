package org.example.bulletin_board_backend.repository;

import org.example.bulletin_board_backend.entity.CategoryAttributeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface CategoryAttributeRepository extends JpaRepository<CategoryAttributeEntity,Long> {

    @Query(value = "select count(attribute_id)>0 from bulletin_board.categories_attributes where attribute_id=:attributeId",nativeQuery = true)
    boolean existsByAttributeId(Long attributeId);


    @Query("select relate from CategoryAttributeEntity relate join fetch relate.attribute where relate.category.id=:categoryId")
    List<CategoryAttributeEntity> findAllByCategoryId(Long categoryId);

    @Query(value = "DELETE FROM bulletin_board.categories_attributes ct" +
            " WHERE (ct.attribute_id=:attributeId and ct.category_id=:categoryId) " +
            "RETURNING *",nativeQuery = true)
    CategoryAttributeEntity deleteByAttributeAndCategoryId(Long categoryId, Long attributeId);

    @Query(value = "SELECT ca.attribute_id FROM bulletin_board.categories_attributes ca WHERE ca.category_id = :categoryId",nativeQuery = true)
    Set<Long> findAllAttributeIdsByCategoryId(Long categoryId);


    boolean existsByCategoryIdAndAttributeId(Long categoryId, Long attributeId);


    List<CategoryAttributeEntity> deleteAllByCategoryIdAndAttributeIdIn(Long categoryId, List<Long> attributeIds);
}
