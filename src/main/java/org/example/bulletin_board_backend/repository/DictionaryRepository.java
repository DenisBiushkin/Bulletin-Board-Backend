package org.example.bulletin_board_backend.repository;

import com.opencsv.bean.CsvToBean;
import org.example.bulletin_board_backend.entity.DictionaryEntriesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DictionaryRepository extends JpaRepository<DictionaryEntriesEntity,Long> {


    // Spring Data JPA корректно обработает null для parent_id
//    List<DictionaryEntriesEntity> findAllByParentIdAndType(Long parentId, DictionaryType type);

    // Если понадобится найти всё дерево (всех потомков)
    @Query("SELECT d FROM DictionaryEntriesEntity d WHERE d.path LIKE :parentPath%")
    List<DictionaryEntriesEntity> findAllSubTree(@Param("parentPath") String parentPath);

    // Возвращает количество найденных записей из переданного списка ID
    long countByIdIn(List<Long> ids);

    @Query(
            value = """
        SELECT *
        FROM bulletin_board.dictionary_entries dc
        WHERE dc.entity_type_id = :entityTypeId
          AND dc.dictionary_type_id= :targetTypeId 
        ORDER BY dc.name
    """,
            nativeQuery = true
    )
    List<DictionaryEntriesEntity> findByEntityTypeIdAndTargetTypeId(
            @Param("entityTypeId") Long entityTypeId,//CAR
            @Param("targetTypeId") Long targetTypeId//Brand
    );
}
