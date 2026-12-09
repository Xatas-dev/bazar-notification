package org.bazar.notification.config;

import org.bazar.notification.utils.repository.JdbcTestHelper;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@TestConfiguration
public class TestConfig {

    @Bean
    JdbcTestHelper jdbcTestHelper(JdbcTemplate jdbcTemplate) {
        return new JdbcTestHelper(jdbcTemplate);
    }
}
