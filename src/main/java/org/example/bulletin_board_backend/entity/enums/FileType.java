package org.example.bulletin_board_backend.entity.enums;


import lombok.Getter;
import org.springframework.web.bind.annotation.GetMapping;

@Getter
public enum FileType {
    IMAGE("image"),

    AUDIO("audio"),
    OTHER("other"),
    VIDEO("video"),
    DOCUMENT("document");

    private final String folder;
    FileType(String folder){
        this.folder = folder;
    }



}
