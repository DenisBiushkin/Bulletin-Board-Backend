package org.example.bulletin_board_backend.mapper;


import org.example.bulletin_board_backend.dto.request.DictionaryEntryRequest;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryAdminResponse;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryResponseDto;
import org.example.bulletin_board_backend.entity.DictionaryEntriesEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DictionaryMapper {

    //@Mapping(target = "parentId", source = "parent.id")
    DictionaryAdminResponse toResponseAdminDto(DictionaryEntriesEntity entity);
    DictionaryResponseDto toResponseDto(DictionaryEntriesEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "path", ignore = true)
    //@Mapping(target = "parent", ignore = true) //хз мб потом добавлю
    DictionaryEntriesEntity toEntity(DictionaryEntryRequest dto);
}