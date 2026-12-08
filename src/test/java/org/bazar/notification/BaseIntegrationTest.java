package org.bazar.notification;

import org.bazar.notification.config.TestConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;

import static org.bazar.notification.config.SharedAppContext.KAFKA;
import static org.bazar.notification.config.SharedAppContext.POSTGRES;

@SpringBootTest(classes = BazarNotificationApplication.class)
@ActiveProfiles("test")
@Import(TestConfig.class)
@Sql(scripts = "classpath:db/scripts/clearTables.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public abstract class BaseIntegrationTest {

    @DynamicPropertySource
    static void containersConfig(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }
}
