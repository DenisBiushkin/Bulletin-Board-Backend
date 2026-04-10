package org.example.bulletin_board_backend.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryAdminRequest {

    private Long parentId;

    @NotNull
    @NotBlank
    private String categoryName;

    @NotNull
    @NotBlank
    private String slug;

    @NotNull
    private Boolean isLeaf; //является ли категория листиком
    // ( можно ли создать от неё объявление или дальше надо брать детей)

}
