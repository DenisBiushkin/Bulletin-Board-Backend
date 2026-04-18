package org.example.bulletin_board_backend.controllers.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.bulletin_board_backend.dto.response.entitytypes.EntityTypeCreateDto;
import org.example.bulletin_board_backend.dto.response.entitytypes.EntityTypeDto;
import org.example.bulletin_board_backend.dto.response.entitytypes.EntityTypeUpdateDto;
import org.example.bulletin_board_backend.service.EntityTypeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/entity-types")
@Tag(
        name = "Технические сущности",
        description = "Администрирование технических доменов (entity_types)"
)
@SecurityRequirement(name = "bearerAuth")
//Смысла в этом контроллера не больше чем в моем существовании
//Но пока пусть будет
public class AdminEntityTypeController {

    private final EntityTypeService entityTypeService;

    public AdminEntityTypeController(EntityTypeService entityTypeService) {
        this.entityTypeService = entityTypeService;
    }

    @PostMapping
    @Operation(summary = "Создать новый entity_type")
    public EntityTypeDto create(@RequestBody EntityTypeCreateDto dto) {
        return entityTypeService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить entity_type по ID")
    public EntityTypeDto update(@PathVariable Long id, @RequestBody EntityTypeUpdateDto dto) {
        return entityTypeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить entity_type по ID")
    public void delete(@PathVariable Long id) {
        entityTypeService.delete(id);
    }

    @GetMapping
    @Operation(summary = "Получить список всех entity_types")
    public List<EntityTypeDto> getAll() {
        return entityTypeService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить entity_type по ID")
    public EntityTypeDto getById(@PathVariable Long id) {
        return entityTypeService.getById(id);
    }
}
