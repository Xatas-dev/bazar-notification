package org.bazar.notification.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jdbc.core.dialect.JdbcDialect;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;

/**
 * Fixed dialect instead of detecting it from a live connection: AOT processing (native image build)
 * creates this bean at build time, where no database is available.
 */
@Configuration(proxyBeanMethods = false)
public class JdbcConfiguration {

    @Bean
    JdbcDialect jdbcDialect() {
        return JdbcPostgresDialect.INSTANCE;
    }
}
