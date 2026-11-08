package com.granacerta.integration;

import com.granacerta.integration.support.AbstractPostgresIntegrationTest;
import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class PostgresInfrastructureIT extends AbstractPostgresIntegrationTest {

    @Autowired
    private DataSource dataSource;
    @Autowired
    private PostgreSQLContainer postgres;
    @Autowired
    private Flyway flyway;
    @Autowired
    private EntityManagerFactory entityManagerFactory;
    @Autowired
    private Environment environment;
    @Autowired
    private ApplicationContext context;

    @Test
    void contextStartsWithMigratedAndValidatedPostgresSchema() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
            assertThat(connection.getMetaData().getDatabaseMajorVersion()).isEqualTo(17);
            assertThat(connection.getMetaData().getURL()).isEqualTo(postgres.getJdbcUrl());
            try (var columns = connection.getMetaData().getColumns(
                    null, "public", "grana_certa_recurrence", "next_occurrence")) {
                assertThat(columns.next()).isTrue();
                assertThat(columns.getString("IS_NULLABLE")).isEqualTo("YES");
            }
        }

        assertThat(flyway.info().applied())
                .extracting(migration -> migration.getVersion().getVersion())
                .containsExactly("0", "1", "2", "3", "4");
        assertThat(flyway.info().applied())
                .allSatisfy(migration -> assertThat(migration.getState()).isEqualTo(MigrationState.SUCCESS));
        assertThat(flyway.info().pending()).isEmpty();
        assertThat(flyway.validateWithResult().validationSuccessful).isTrue();

        // Context startup creates the EntityManagerFactory only after Flyway and schema validation.
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
        assertThat(entityManagerFactory.isOpen()).isTrue();
        assertThat(entityManagerFactory.getMetamodel().getEntities()).isNotEmpty();
        assertThat(context.getBeansOfType(ConnectionFactory.class)).isEmpty();
        assertThat(context.containsBean("pluggyConnectionClient")).isFalse();
    }
}
