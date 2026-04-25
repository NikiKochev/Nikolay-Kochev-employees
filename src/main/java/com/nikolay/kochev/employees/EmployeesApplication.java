package com.nikolay.kochev.employees;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootApplication
@Slf4j
public class EmployeesApplication {

    private static final PostgreSQLContainer<?> POSTGRES_CONTAINER = new PostgreSQLContainer<>("postgres:16").withDatabaseName("testdb").withUsername("testuser").withPassword("testpass");

    static {
        POSTGRES_CONTAINER.start();

        System.setProperty("spring.datasource.url", POSTGRES_CONTAINER.getJdbcUrl());
        System.setProperty("spring.datasource.username", POSTGRES_CONTAINER.getUsername());
        System.setProperty("spring.datasource.password", POSTGRES_CONTAINER.getPassword());

        log.info("System properties set for Spring DataSource: spring.datasource.url={}, spring.datasource.username={}, spring.datasource.password={}",
                System.getProperty("spring.datasource.url"),
                System.getProperty("spring.datasource.username"),
                System.getProperty("spring.datasource.password"));

        log.info("System properties set for FlayWay: flyway.url={}, flyway.user={}, flyway.password={}",
                System.getProperty("flyway.url"),
                System.getProperty("flyway.user"),
                System.getProperty("flyway.password"));


        System.setProperty("spring.datasource.driver-class-name", "org.postgresql.Driver");
    }

    public static void main(String[] args) {
        SpringApplication.run(EmployeesApplication.class, args);
    }
}
