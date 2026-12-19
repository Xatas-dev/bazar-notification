package org.bazar.notification.utils;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.push.PushBody;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PushJobReader {

    private final JdbcClient jdbcClient;
    private final JsonMapper jsonMapper;

    public List<Push> findAll() {
        return jdbcClient.sql("select user_id, payload::text as payload from push_job order by id")
                .query((rs, rowNum) -> new Push(rs.getObject("user_id", UUID.class),
                        jsonMapper.readValue(rs.getString("payload"), PushBody.class)))
                .list();
    }
}
