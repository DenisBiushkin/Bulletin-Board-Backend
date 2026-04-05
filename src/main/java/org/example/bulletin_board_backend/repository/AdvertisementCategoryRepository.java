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

    //для children
    // id=6
    // потомков содержащих 6 не вернет
    // Да: .5.19.6
    // Нет: .1.6.16.4.
    //Ремарка, нужно именно .1.6.16.4.
    //Изменить потом название
    @Query("select ct from CategoriesEntity ct where " +
            "(ct.level =(select ct1.level+1 from CategoriesEntity ct1  where ct1.id = :segment))" +
            "and (ct.path Like CONCAT('%.',:segment,'.%'))")
    List<CategoriesEntity> findByPathLast(@Param("segment") Long parentId);

    //для крошек
    //получаем всё и hasChildren(т.к @Formula не в Native не пашет а ResultSet ожидает для маппинга)
    //вытаскиваем все Id из path,перегоняем в arrayLong и получаем каждого
    @Query(value = """
        select *,(select count(*)>0 from bulletin_board.categories c where c.parent_id=:childId) hasChildren
        from bulletin_board.categories ct where ct.id in
        (Select unnest(array_remove((string_to_array(tg.path,'.')),'')::bigint[]) from bulletin_board.categories tg where tg.id=:childId)
        order by ct.level asc 
                                           
""",nativeQuery = true)
    List<CategoriesEntity> findParentChain(@Param("childId") Long childId);

    //join fetch тут не прокатит(бд упадет раньше чем достанем данные)
    @Query("select ct from CategoriesEntity ct" +
            " where (ct.path Like CONCAT('.',:segment,'.%'))"
    )
    List<CategoriesEntity> findByPathFist(@Param("segment") Long parentId);


    //parentId существует
    //Проверка чтобы в этой иерархии parentId(не вниз не вверх не было с таким именем) его вообще не был

    boolean existsBySlug(String slug);

    @Query(value = "SELECT cat.*, " +
            "(SELECT COUNT(*) > 0 FROM bulletin_board.categories c WHERE c.parent_id = cat.id) as hasChildren " +
            "FROM bulletin_board.categories cat " +
            "WHERE cat.parent_id IS NULL", nativeQuery = true)
    //TODO переделать под LEVEL
    List<CategoriesEntity> findRootCategories();
}
