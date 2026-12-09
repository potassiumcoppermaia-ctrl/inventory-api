package com.inventory.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import javax.sql.DataSource;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Enable this test during the live demo after Flyway is added and configured.
 * Requires a reachable PostgreSQL instance (e.g. via Docker Compose).
 */
@Disabled("Enable after Flyway is configured")
@SpringBootTest
class FlywayMigrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayAppliesMigrationsAndCreatesRequiredTables() throws Exception {
        assertThat(tableExists("flyway_schema_history")).isTrue();
        assertThat(tableExists("products")).isTrue();
        assertThat(tableExists("warehouses")).isTrue();
        assertThat(tableExists("inventory")).isTrue();

        Integer appliedMigrations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = true", Integer.class);

        assertThat(appliedMigrations).isGreaterThanOrEqualTo(2);
    }

    private boolean tableExists(String tableName) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet tables = metaData.getTables(null, null, tableName, new String[] {"TABLE"})) {
                if (tables.next()) {
                    return true;
                }
            }
            // PostgreSQL folds unquoted identifiers to lower case; also check uppercase just in case.
            try (ResultSet tables =
                    metaData.getTables(null, null, tableName.toUpperCase(), new String[] {"TABLE"})) {
                return tables.next();
            }
        }
    }
}
