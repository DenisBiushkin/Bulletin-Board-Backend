package org.example.bulletin_board_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Formula;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "categories",schema = "bulletin_board")
public class CategoriesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    private String name;

    private Integer level;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "path",nullable = false)
    private String path;

    @Column(name = "slug",nullable = false)
    private String slug;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    //надо будет разобраться
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", nullable = true)
    private CategoriesEntity parent;

    @Formula("(SELECT COUNT(*) > 0 FROM bulletin_board.categories c WHERE c.parent_id = id)")
    private Boolean hasChildren;

    @Column(name = "leaf")
    private Boolean isLeaf;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CategoriesEntity> children = new ArrayList<>();

    //TODO убрать потом Eager
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "entity_types_id", nullable = false)
    private EntityTypeEntity entityTypesEntities ;

    public void addParent(CategoriesEntity parent){
        this.parent = parent;
    }

    @PrePersist
    private void  prePersist(){
        createdAt = LocalDateTime.now();
    }

    public void addChild(CategoriesEntity saved) {
        children.add(saved);
        saved.setParent(this);
    }
}
