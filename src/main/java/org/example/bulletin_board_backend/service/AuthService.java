package org.example.bulletin_board_backend.service;

import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.bulletin_board_backend.dto.request.LoginRequest;
import org.example.bulletin_board_backend.dto.request.RegisterRequest;
import org.example.bulletin_board_backend.dto.response.AuthResponse;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.entity.enums.UserRole;
import org.example.bulletin_board_backend.props.KeycloakProperties;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import jakarta.ws.rs.BadRequestException;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final Keycloak keycloak;
    private final KeycloakProperties kcProperties;
    private final UserRepository userRepository;

    public void registerUser(RegisterRequest request) {
        var realm = kcProperties.getRealm();

        //обьект в keycloak
        UserRepresentation kcUser = new UserRepresentation();
        kcUser.setUsername(request.getUsername());
        kcUser.setEmail(request.getEmail());
        kcUser.setFirstName(request.getFirstName());
        kcUser.setLastName(request.getLastName());
        kcUser.setEnabled(true);
        kcUser.setEmailVerified(true);
        kcUser.setRequiredActions(Collections.emptyList());

        //Установка пароля(если не поставить автомат поставит что надо валидировать)
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getPassword());
        credential.setTemporary(false);
        kcUser.setCredentials(List.of(credential));

        //Отправка в Keycloak
        try (Response response = keycloak.realm(realm).users().create(kcUser)) {
            if (response.getStatus() == 409) {
                throw new RuntimeException("Пользователь уже существует");
            }
            if (response.getStatus() != 201) {
                throw new RuntimeException("Ошибка Keycloak: " + response.getStatus());
            }

            String userId = CreatedResponseUtil.getCreatedId(response);

            //Сохранение в локальную БД
            UserEntity localUser = UserEntity.builder()
                    .keycloakId(userId)
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .passwordHash(request.getPassword())
                    .firstName(request.getFirstName())
                     .lastName(request.getLastName())
                    .role(UserRole.USER)
                    .build();

            userRepository.save(localUser);
            log.info("Пользователь {} успешно создан через Builder", request.getUsername());
        }
    }

    public AuthResponse loginUser(LoginRequest request) {
        log.info("Попытка входа для пользователя: {}", request.getUsername());

        try (Keycloak loginKeycloak = KeycloakBuilder.builder()
                .serverUrl(kcProperties.getServerUrl())
                .realm(kcProperties.getRealm())
                .grantType(OAuth2Constants.PASSWORD)
                .clientId(kcProperties.getClientId())
                .clientSecret(kcProperties.getClientSecret())
                .username(request.getUsername())
                .password(request.getPassword())
                .build()) {

            //Попытка получения токена
            AccessTokenResponse kcResponse = loginKeycloak.tokenManager().getAccessToken();

            //TODO нужно проверить наличие юзера в БД
            //TODO если логиниться админ выдать роль админа и записать в бд

            return new AuthResponse(
                    kcResponse.getToken(),
                    kcResponse.getRefreshToken(),
                    kcResponse.getExpiresIn(),
                    kcResponse.getTokenType()
            );
        } catch (BadRequestException e) {
            try (Response response = e.getResponse()) {
                String errorEntity = response.readEntity(String.class);
                log.error("Keycloak 400 Error: {}", errorEntity);
                if (errorEntity.contains("Account is not fully set up")) {
                    throw new RuntimeException("Аккаунт не настроен: подтвердите Email или смените временный пароль в Keycloak");
                }

                if (errorEntity.contains("invalid_grant")) {
                    throw new RuntimeException("Неверный логин или пароль");
                }
                throw new RuntimeException("Ошибка авторизации: " + errorEntity);
            }
        } catch (NotAuthorizedException e) {
            // Ошибка 401 обычно связана с неверным clientSecret
            log.error("Keycloak 401 Error: проверьте Client Secret или настройки клиента");
            throw new RuntimeException("Ошибка конфигурации сервера (401)");
        } catch (Exception e) {
            log.error("Unexpected error during login: ", e);
            throw new RuntimeException("Непредвиденная ошибка при входе");
        }
    }
    public AuthResponse refreshToken(String refreshToken) {
        String url = kcProperties.getServerUrl() + "/realms/" + kcProperties.getRealm() + "/protocol/openid-connect/token";

        RestTemplate restTemplate = new RestTemplate();

        //тело x-www-form-urlencoded
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("grant_type", "refresh_token");
        map.add("refresh_token", refreshToken);
        map.add("client_id", kcProperties.getClientId());
        map.add("client_secret", kcProperties.getClientSecret());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(map, headers);

        try {
            ResponseEntity<AccessTokenResponse> response = restTemplate.postForEntity(url, entity, AccessTokenResponse.class);
            AccessTokenResponse body = response.getBody();

            return new AuthResponse(
                    body.getToken(),
                    body.getRefreshToken(),
                    body.getExpiresIn(),
                    body.getTokenType()
            );
        } catch (HttpClientErrorException.BadRequest e) {
            log.error("Keycloak Refresh Error: {}", e.getResponseBodyAsString());
            throw new RuntimeException("Сессия истекла. Пожалуйста, войдите снова.");
        } catch (Exception e) {
            log.error("Unexpected error during token refresh", e);
            throw new RuntimeException("Не удалось обновить токен");
        }
    }
}