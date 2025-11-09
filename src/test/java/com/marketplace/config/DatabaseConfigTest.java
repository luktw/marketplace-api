package com.marketplace.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for DatabaseConfig
 * Verifies database configuration and connection setup
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Database Configuration Tests")
class DatabaseConfigTest {

    @Autowired(required = false)
    private DataSource dataSource;

    @Test
    @DisplayName("Should successfully create database configuration")
    void shouldCreateDatabaseConfiguration() {
        // Given
        DatabaseConfig config = new DatabaseConfig(
            "jdbc:postgresql://localhost:5432/test",
            "testuser",
            "testpass",
            "org.postgresql.Driver"
        );

        // Then
        assertThat(config).isNotNull();
    }

    @Test
    @DisplayName("Should provide DataSource bean in test profile")
    void shouldProvideDataSourceBean() {
        // Then
        // In test profile, an H2 DataSource is automatically configured by Spring Boot
        // This test verifies that the database configuration doesn't prevent test execution
        assertThat(dataSource).isNotNull();
    }
}
