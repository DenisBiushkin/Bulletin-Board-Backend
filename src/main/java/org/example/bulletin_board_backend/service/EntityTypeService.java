package org.example.bulletin_board_backend.service;


import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.entitytypes.EntityTypeCreateDto;
import org.example.bulletin_board_backend.dto.response.entitytypes.EntityTypeDto;
import org.example.bulletin_board_backend.dto.response.entitytypes.EntityTypeUpdateDto;
import org.example.bulletin_board_backend.entity.EntityTypeEntity;
import org.example.bulletin_board_backend.repository.EntityTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntityTypeService {

    private final EntityTypeRepository repo;


    public EntityTypeDto create(EntityTypeCreateDto dto) {
        EntityTypeEntity entity = new EntityTypeEntity();
        entity.setName(dto.getName());
        return toDto(repo.save(entity));
    }

    public EntityTypeDto update(Long id, EntityTypeUpdateDto dto) {
        EntityTypeEntity entity = repo.findById(id).orElseThrow();
        entity.setName(dto.getName());
        return toDto(repo.save(entity));
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public List<EntityTypeDto> getAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public EntityTypeDto getById(Long id) {
        return toDto(repo.findById(id).orElseThrow());
    }

    private EntityTypeDto toDto(EntityTypeEntity e) {
        EntityTypeDto dto = new EntityTypeDto();
        dto.setId(e.getId());
        dto.setName(e.getName());
        return dto;
    }
}