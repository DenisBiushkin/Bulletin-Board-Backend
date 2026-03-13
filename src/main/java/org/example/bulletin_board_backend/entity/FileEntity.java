package org.example.bulletin_board_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.enums.AdvertisementStatus;
import org.example.bulletin_board_backend.entity.enums.FileType;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "files",schema = "bulletin_board")
public class FileEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "original_name")
    private String originalName;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "entity_type")
    @Enumerated(EnumType.STRING)
    private FileType entityType;

    @Column(name = "size")
    private Long size;

    @Column(name = "url")
    private String url;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "created_id")
    private UserEntity owner;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

}
