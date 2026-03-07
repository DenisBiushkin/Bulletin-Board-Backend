package org.example.bulletin_board_backend.integration;

import org.assertj.core.api.Assertions;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.response.CategoryAdminDto;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.example.bulletin_board_backend.service.CategoryService;
import org.example.bulletin_board_backend.testcontainers.AbstractPostgresContainerTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.containers.PostgreSQLContainer;

public class CategoryServiceIT extends AbstractPostgresContainerTest {

    @Autowired
    private CategoryService categoryService;


    @Test
    public void testCreateCategory(){
        CategoryAdminRequest categoryAdminRequest = CategoryAdminRequest.builder()
                .categoryName("Электроника")
                .parentId(null)
                .slug("electronics")
                .build();

        CategoryAdminDto categoryAdminDto = CategoryAdminDto.builder()
                .id(1L)
                .path(".1.")
                .slug("electronics")
                .parentId(null)
                .level(1)
                .sortOrder(0)
                .build();

        var result= categoryService.create(categoryAdminRequest);

        Assertions.assertThat(result).isNotNull();



    }

}
