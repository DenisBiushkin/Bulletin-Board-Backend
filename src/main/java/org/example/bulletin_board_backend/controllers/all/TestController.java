package org.example.bulletin_board_backend.controllers.all;


import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeValueRequest;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeValueResponse;
import org.example.bulletin_board_backend.dto.response.util.ApiResponse;
import org.example.bulletin_board_backend.entity.attribute.response.AttributeConfigDto;
import org.example.bulletin_board_backend.service.AttributeSchemaService;
import org.example.bulletin_board_backend.service.AttributesValueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/test")
@Tag(
        name = "Тестовый контроллер для отладки отладки Pulymorphic Serialization",
        description = ""
)
@RequiredArgsConstructor
public class TestController {


    private final AttributeSchemaService attributeSchemaService;
    private final AttributesValueService attributeValueService;

    @GetMapping("")
    public ResponseEntity<ApiResponse<List<AttributeConfigDto>>> get() {
        return ResponseEntity.ok(ApiResponse.error(""));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createAttribute(
           @RequestBody List<AttributeValueRequest> attributeValueRequest) {
        attributeValueService.saveAttributes(4L,6L,attributeValueRequest);
        return ResponseEntity.ok(ApiResponse.error(null));
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<ApiResponse< List<AttributeValueResponse> >> getAllAttributeValues(
    @PathVariable("id") Long id) {
        var result = attributeValueService.getAttributeValueByAdvertisementId(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }


}
