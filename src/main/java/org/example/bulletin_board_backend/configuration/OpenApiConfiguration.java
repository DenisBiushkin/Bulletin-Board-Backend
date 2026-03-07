package org.example.bulletin_board_backend.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI api() {
        Contact myContact = new Contact();
        myContact.setName("Denis Biushkin");
        myContact.setEmail("den.biushkin@mail.ru");
        return new OpenAPI()
                .info(new Info().title("Bulletin Board Backend API")
                        .version("0.7.0")
                        .contact(myContact)
                        .description("API для доски объявлений"));
    }
}
