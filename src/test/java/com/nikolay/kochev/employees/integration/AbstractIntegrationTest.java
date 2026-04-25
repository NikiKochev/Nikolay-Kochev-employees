package com.nikolay.kochev.employees.integration;

import com.nikolay.kochev.employees.EmployeesApplication;
import com.nikolay.kochev.employees.dto.auth.LoginRequest;
import com.nikolay.kochev.employees.dto.auth.LoginResponse;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static com.nikolay.kochev.employees.config.RestApiRoutes.LOGIN;

@Testcontainers
@SpringBootTest(classes = {EmployeesApplication.class},
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES_CONTAINER =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));

    static {
        POSTGRES_CONTAINER.setWaitStrategy(Wait.forListeningPort());
        POSTGRES_CONTAINER.start();
    }

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void registerDatabaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES_CONTAINER::getUsername);
        registry.add("spring.datasource.password", POSTGRES_CONTAINER::getPassword);
    }

    protected RestClient getRestClient() {
        return RestClient.create("http://localhost:" + port);
    }

    protected String getToken() {
        var body = LoginRequest.builder()
                .username("admin")
                .password("1234")
                .build();
        return getRestClient()
                .post()
                .uri(LOGIN)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(LoginResponse.class)
                .getToken();
    }

    protected HttpHeaders getAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getToken());
        return headers;
    }
}
