package com.finance.api.integration.testcontainers;

import org.junit.jupiter.api.BeforeAll;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
public abstract class PostgreSQLContainerConfig {
    
    @Container
    protected static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
        DockerImageName.parse("postgres:16-alpine")
    )
        .withDatabaseName("test_db")
        .withUsername("test")
        .withPassword("test");
    
    @BeforeAll
    protected static void startContainers() {
        postgres.start();
    }
}