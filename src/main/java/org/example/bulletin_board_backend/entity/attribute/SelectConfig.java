package org.example.bulletin_board_backend.entity.attribute;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public class SelectConfig extends AttributeConfig {
    @Schema(description = "List of available options", example = "[\"Option 1\", \"Option 2\", \"Option 3\"]")
    private List<Option> options;
}