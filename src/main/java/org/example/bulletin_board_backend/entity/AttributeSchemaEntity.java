package org.example.bulletin_board_backend.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeConfig;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "attributes",schema = "bulletin_board")
//таблица только для ФИЛЬТРАЦИИ!!! по возможным параметрам
//Для каждой категории есть свой набор характеристик(атрибутов) для поиска
//@TypeDef(name = "json", typeClass = JsonType.class)
public class AttributeSchemaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "name", nullable = false)
    //имя строки в фильтрах
    private String name;

    @Column(name = "label", nullable = false)
    //имя строки в фильтрах
    private String label;

    //как интерпритировать json
    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private AttributeType attributeType;

    //поле нужно хранить как JSON
//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(columnDefinition = "jsonb",name ="config")
//    private AttributeConfig config;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb",name ="config")
    private AttributeConfig config;

    @Column(name = "created_at")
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
