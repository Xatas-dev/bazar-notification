package org.bazar.notification.utils.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

/** Direct DB access for preparing and checking test data, bypassing the application. */
@RequiredArgsConstructor
public class JdbcTestHelper {

    private final JdbcTemplate jdbcTemplate;

    public long count(String table) {
        Long count = jdbcTemplate.queryForObject("select count(*) from " + table, Long.class);
        return count == null ? 0 : count;
    }
}
