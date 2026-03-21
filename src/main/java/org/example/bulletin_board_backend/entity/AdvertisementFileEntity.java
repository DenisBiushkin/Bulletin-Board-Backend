package org.example.bulletin_board_backend.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "advertisement_files",schema = "bulletin_board")
public class AdvertisementFileEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "position")
    private Integer position;

    @ManyToOne
    @JoinColumn(name = "advert_id")
    private AdvertisementEntity advertisement;

    @ManyToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "files_id")
    private FileMetaDataEntity file;
}
