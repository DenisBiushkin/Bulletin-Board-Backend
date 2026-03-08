package org.example.bulletin_board_backend.service;

import org.assertj.core.api.Assertions;
import org.example.bulletin_board_backend.dto.request.CategoryAdminRequest;
import org.example.bulletin_board_backend.dto.response.CategoryAdminDto;
import org.example.bulletin_board_backend.entity.CategoriesEntity;
import org.example.bulletin_board_backend.mapper.CategoryAdminMapper;
import org.example.bulletin_board_backend.repository.AdvertisementCategoryRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;




//@RunWith(Runuble) ->ExtensionModel
//@ExtendWith(SpringExtension.class)
//@ContextConfiguration(classes = {
//        SpringStarterApplication.class,
//},
//        initializers = {ConfigDataApplicationContextInitializer.class}
//)
//эта аннотация равна тому что сверху
//@SpringBootTest

@Disabled
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    CategoryAdminMapper categoryAdminMapper;

    @Mock
    AdvertisementCategoryRepository categoryRepository;

    @InjectMocks
    CategoryService categoryService;

    @Test
    void shouldThrowExceptionIfParentIdNotExist() {
        //GIVEN
        CategoryAdminRequest categoryAdminRequest = CategoryAdminRequest.builder()
                .categoryName("Электроника")
                .parentId(1L)
                .slug("electronics")
                .build();
        Mockito.when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        //When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            categoryService.create(categoryAdminRequest);
        });

    }

    @Test
    void shouldThrowExceptionIfNameExist() {
        //GIVEN
        CategoryAdminRequest categoryAdminRequest = CategoryAdminRequest.builder()
                .categoryName("Электроника")
                .parentId(1L)
                .slug("electronics")
                .build();
        Mockito.when(categoryRepository.existsByName(categoryAdminRequest.getCategoryName()))
                .thenReturn(false);

        //When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            categoryService.create(categoryAdminRequest);
        });
    }

    @Test
    void shouldCreateRootCategory() {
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
                .build();

    }

}