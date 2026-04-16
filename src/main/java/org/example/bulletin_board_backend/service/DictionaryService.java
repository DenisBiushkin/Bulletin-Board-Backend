package org.example.bulletin_board_backend.service;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.DictionaryEntryRequest;
import org.example.bulletin_board_backend.dto.response.attribute.config.OptionResponse;
import org.example.bulletin_board_backend.dto.response.attribute.config.ReferenceValueResponse;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryAdminResponse;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryResponseDto;
import org.example.bulletin_board_backend.entity.DictionaryEntriesEntity;
import org.example.bulletin_board_backend.entity.DictionaryTypeEntity;
import org.example.bulletin_board_backend.entity.EntityTypeEntity;
import org.example.bulletin_board_backend.mapper.DictionaryMapper;
import org.example.bulletin_board_backend.repository.DictionaryRepository;
import org.example.bulletin_board_backend.repository.DictionaryTypeRepository;
import org.example.bulletin_board_backend.repository.EntityTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DictionaryService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryTypeRepository dictionaryTypeRepository;
    private final EntityTypeRepository entityTypeRepository;
    private final DictionaryMapper dictionaryMapper;


    //APPROVED
    @Transactional
    public DictionaryAdminResponse create(DictionaryEntryRequest dictionaryEntryRequest) {

        DictionaryTypeEntity dictionaryType =dictionaryTypeRepository.findById(dictionaryEntryRequest.typeId())
                .orElseThrow(
                        ()->new EntityNotFoundException("DictionaryType Not Found "+dictionaryEntryRequest.typeId()));
        EntityTypeEntity entityType = entityTypeRepository.findById(dictionaryEntryRequest.entityTypeId()).orElseThrow(()->new EntityNotFoundException("EntityType Not Found"));

        DictionaryEntriesEntity entry = dictionaryMapper.toEntity(dictionaryEntryRequest);


        DictionaryEntriesEntity parent = null;

        if (dictionaryEntryRequest.parentId() != null) {
            parent = dictionaryRepository.findById(dictionaryEntryRequest.parentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent not found id "+dictionaryEntryRequest.parentId()));
          //  entry.setParent(parent);
        }
        entry.setTypeEntity(dictionaryType);
        entry.setEntityTypeEntity(entityType);

        //Сохраняем, чтобы получить ID
        entry = dictionaryRepository.save(entry);
        // Формируем путь на основе ID
        String prefix = (parent != null) ? parent.getPath() : ".";
        entry.setPath(prefix + entry.getId() + ".");
        // Обновляем запись с путем
        return dictionaryMapper.toResponseAdminDto(dictionaryRepository.save(entry));
    }

    public DictionaryAdminResponse getById(Long id) {
        return dictionaryRepository.findById(id)
                .map(dictionaryMapper::toResponseAdminDto)
                .orElseThrow(() -> new EntityNotFoundException("Entry not found"));
    }
    public DictionaryResponseDto getByIdPublic(Long id) {
        return dictionaryRepository.findById(id)
                .map(dictionaryMapper::toResponseDto)
                .orElseThrow(() -> new EntityNotFoundException("Entry not found"));
    }

    //APPROVED
    @Transactional
    public List<DictionaryAdminResponse> createBulk(List<DictionaryEntryRequest> dtos) {
        return dtos.stream()
                .map(this::create) // Используем уже готовую логику создания с генерацией path
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        if (!dictionaryRepository.existsById(id)) {
            throw new EntityNotFoundException("Entry not found");
        }
        dictionaryRepository.deleteById(id);
    }

    public List<DictionaryResponseDto> getByTypeAndEntityType(
            String type, Long entityTypeId
    ) {
        return List.of(DictionaryResponseDto.builder().build());
    }

    public List<DictionaryAdminResponse> getChildren(Long parentId, Long typeId) {
        return List.of(DictionaryAdminResponse.builder().build());
    }


}
