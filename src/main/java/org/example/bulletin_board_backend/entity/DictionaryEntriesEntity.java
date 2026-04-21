package org.example.bulletin_board_backend.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



import java.time.LocalDateTime;

@Entity
@Table(name = "dictionary_entries", schema = "bulletin_board")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DictionaryEntriesEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 255)
    private String path;

    @Column(nullable = false, length = 128)
    private String name;

//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false, length = 128)
//    private DictionaryType type;
//
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dictionary_type_id")
    private DictionaryTypeEntity typeEntity;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entity_type_id")
    private EntityTypeEntity entityTypeEntity;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "parent_id")
//    private DictionaryEntry parent;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;


    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
