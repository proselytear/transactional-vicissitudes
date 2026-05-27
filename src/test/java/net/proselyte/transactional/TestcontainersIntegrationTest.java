package net.proselyte.transactional;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.contributor.Status;

class TestcontainersIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    HealthEndpoint healthEndpoint;

    @Test
    void applicationStartsFlywayAppliesMigrationsAndHealthIsUp() {
        Integer tableCount = jdbcTemplate.queryForObject("""
                select count(*)
                from information_schema.tables
                where table_schema = 'public'
                  and table_name in ('orders', 'customers', 'outbox_messages')
                """, Integer.class);

        assertThat(tableCount).isEqualTo(3);
        assertThat(healthEndpoint.health().getStatus()).isEqualTo(Status.UP);
    }
}
