package com.careerops.common.db;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerops.CareerOpsApplication;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(classes = CareerOpsApplication.class)
@ActiveProfiles("test")
class DatabaseMigrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:17-alpine"));

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void migratesSchemaFromZeroAndCreatesExpectedTables() {
        List<String> tables = jdbcTemplate.queryForList(
                """
                SELECT table_name
                FROM information_schema.tables
                WHERE table_schema = 'public'
                """,
                String.class
        );

        assertThat(tables).contains(
                "flyway_schema_history",
                "users",
                "refresh_tokens",
                "companies",
                "vacancies",
                "applications",
                "interviews",
                "contacts",
                "timeline_events"
        );
    }

    @Test
    void createsImportantConstraintsAndIndexes() {
        List<String> constraints = jdbcTemplate.queryForList(
                """
                SELECT conname
                FROM pg_constraint
                WHERE conname IN (
                    'uq_users_email',
                    'uq_refresh_tokens_token_hash',
                    'fk_refresh_tokens_owner',
                    'fk_vacancies_company',
                    'fk_interviews_application',
                    'fk_timeline_events_owner'
                )
                """,
                String.class
        );

        assertThat(constraints).containsExactlyInAnyOrder(
                "uq_users_email",
                "uq_refresh_tokens_token_hash",
                "fk_refresh_tokens_owner",
                "fk_vacancies_company",
                "fk_interviews_application",
                "fk_timeline_events_owner"
        );

        List<String> indexes = jdbcTemplate.queryForList(
                """
                SELECT indexname
                FROM pg_indexes
                WHERE schemaname = 'public'
                  AND indexname IN (
                    'idx_refresh_tokens_owner_valid',
                    'uq_companies_owner_lower_name_active',
                    'uq_applications_owner_vacancy_active',
                    'idx_vacancies_owner_deadline',
                    'idx_contacts_owner_name',
                    'idx_timeline_owner_entity'
                  )
                """,
                String.class
        );

        assertThat(indexes).containsExactlyInAnyOrder(
                "idx_refresh_tokens_owner_valid",
                "uq_companies_owner_lower_name_active",
                "uq_applications_owner_vacancy_active",
                "idx_vacancies_owner_deadline",
                "idx_contacts_owner_name",
                "idx_timeline_owner_entity"
        );
    }
}
