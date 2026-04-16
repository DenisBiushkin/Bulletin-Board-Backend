package org.example.bulletin_board_backend.dto.request;


public record DictionaryEntryRequest(
    String name,
    Long typeId,//BRAND MODEL
    Long parentId,
     Long entityTypeId
) {

}