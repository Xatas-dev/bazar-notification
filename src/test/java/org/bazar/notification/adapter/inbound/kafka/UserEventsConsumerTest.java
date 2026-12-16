package org.bazar.notification.adapter.inbound.kafka;

import org.bazar.notification.KafkaIntegrationTest;
import org.bazar.notification.adapter.inbound.kafka.dto.UserEvent;
import org.bazar.notification.adapter.outbound.user.persistence.UserCopyEntity;
import org.bazar.notification.adapter.outbound.user.persistence.UserCopyEntityRepository;
import org.bazar.notification.utils.KafkaEventSender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.bazar.notification.utils.AwaitUtils.awaitAsserted;
import static org.bazar.notification.utils.AwaitUtils.awaitStable;

class UserEventsConsumerTest extends KafkaIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final Instant T1 = Instant.parse("2026-12-14T10:00:00.000001Z");
    private static final Instant T2 = Instant.parse("2026-12-14T11:00:00.000002Z");
    private static final Instant T3 = Instant.parse("2026-12-14T12:00:00.000003Z");

    @Autowired
    private KafkaEventSender kafkaEventSender;
    @Autowired
    private UserCopyEntityRepository userCopyEntityRepository;

    @Test
    @DisplayName("CREATE stores the user")
    void userCreate_storesUser() {
        kafkaEventSender.send(new UserEvent.Created(USER_ID, T1, "Pens"));

        awaitAsserted(() -> assertThat(userCopyEntityRepository.findById(USER_ID))
                .contains(new UserCopyEntity(USER_ID, "Pens", null, T1)));
    }
}
