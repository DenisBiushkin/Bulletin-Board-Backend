package org.example.bulletin_board_backend.dto.request;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.bulletin_board_backend.entity.enums.UserRole;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {

    @NotBlank(message = "Требуется указать имя")
    private String username;

    @NotBlank(message = "Требуется указать пароль")
    private String password;

    @NotBlank(message = "Требуется указать email")
    private String email;

    @NotBlank(message = "Требуется указать вашу роль(ADMIN or USER)")
    @Builder.Default
    private UserRole role =  UserRole.USER;

}
