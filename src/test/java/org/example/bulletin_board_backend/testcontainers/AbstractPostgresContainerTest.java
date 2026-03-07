package org.example.bulletin_board_backend.testcontainers;

import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


@SpringBootTest
public abstract class AbstractPostgresContainerTest {

    public static final PostgreSQLContainer<?> POSTGRES_CONTAINER =
            new PostgreSQLContainer<>("postgres:15")
                    .withDatabaseName("bulletin_board_backend")
                    .withUsername("test")
                    .withPassword("test")
                    //  .withInitScript("schema.sql")
                    .withReuse(true); // Переиспользование контейнера между тестами

    @DynamicPropertySource
    static void registerDatabaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES_CONTAINER::getUsername);
        registry.add("spring.datasource.password", POSTGRES_CONTAINER::getPassword);
        registry.add("spring.datasource.driver-class-name",
                () -> "org.postgresql.Driver");

        // Hibernate properties
        registry.add("spring.jpa.properties.hibernate.default_schema", () -> "bulletin_board");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.show-sql", () -> "true");
        registry.add("spring.jpa.properties.hibernate.format_sql", () -> "true");
    }
    static {
        POSTGRES_CONTAINER.start();
        try (Connection connection = DriverManager.getConnection(
                POSTGRES_CONTAINER.getJdbcUrl(),
                POSTGRES_CONTAINER.getUsername(),
                POSTGRES_CONTAINER.getPassword())) {
            connection.createStatement()
                    .execute("CREATE SCHEMA IF NOT EXISTS bulletin_board");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}