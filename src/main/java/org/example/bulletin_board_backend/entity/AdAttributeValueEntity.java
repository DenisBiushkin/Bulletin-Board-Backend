package org.example.bulletin_board_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "advertisement_attribute_values",schema = "bulletin_board")
public class AdAttributeValueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advertisement_id", nullable = false)
    private AdvertisementEntity  advertisement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id", nullable = false)
    private AttributeSchemaEntity attributeSchema;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dictionary_value_id", nullable = true) // Явно указываем, что null допустим
    private DictionaryEntriesEntity dictionaryEntry;

    @Column(name = "num_value")
    private Double numberValue;

    @Column(name = "raw_value")
    private String stringValue;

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