package org.example.bulletin_board_backend.service;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.DictionaryEntryRequest;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryAdminResponse;
import org.example.bulletin_board_backend.dto.response.dictionary.DictionaryResponseDto;
import org.example.bulletin_board_backend.entity.DictionaryEntriesEntity;
import org.example.bulletin_board_backend.entity.enums.DictionaryType;
import org.example.bulletin_board_backend.mapper.DictionaryMapper;
import org.example.bulletin_board_backend.repository.DictionaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DictionaryService {

    private final DictionaryRepository repository;
    private final DictionaryMapper mapper;

    @Transactional
    public DictionaryAdminResponse create(DictionaryEntryRequest dto) {
        DictionaryEntriesEntity entry = mapper.toEntity(dto);
        DictionaryEntriesEntity parent = null;
        if (dto.parentId() != null) {
            parent = repository.findById(dto.parentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent not found"));
          //  entry.setParent(parent);
        }
        //Сохраняем, чтобы получить ID
        entry = repository.save(entry);
        // Формируем путь на основе ID
        String prefix = (parent != null) ? parent.getPath() : ".";
        entry.setPath(prefix + entry.getId() + ".");
        // Обновляем запись с путем
        return mapper.toResponseAdminDto(repository.save(entry));
    }

    public DictionaryAdminResponse getById(Long id) {
        return repository.findById(id)
                .map(mapper::toResponseAdminDto)
                .orElseThrow(() -> new EntityNotFoundException("Entry not found"));
    }
    public DictionaryResponseDto getByIdPublic(Long id) {
        return repository.findById(id)
                .map(mapper::toResponseDto)
                .orElseThrow(() -> new EntityNotFoundException("Entry not found"));
    }


    public List<DictionaryAdminResponse> getChildren(Long parentId, DictionaryType type) {
        // Если parentId null — ищем корни, если нет — детей конкретного узла
//        return repository.findAllByParentIdAndType(parentId, type)
//                .stream()
//                .map(mapper::toResponseDto)
//                .toList();

        return new ArrayList<DictionaryAdminResponse>();
    }

    @Transactional
    public List<DictionaryAdminResponse> createBulk(List<DictionaryEntryRequest> dtos) {
        return dtos.stream()
                .map(this::create) // Используем уже готовую логику создания с генерацией path
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Entry not found");
        }
        repository.deleteById(id);
    }

    public List<DictionaryResponseDto> getByTypeAndEntityType(
            String type, Long entityTypeId
    ) {
        return List.of(DictionaryResponseDto.builder().build());
    }
}
