package org.bazar.notification;

import org.bazar.notification.config.KafkaTestTopics;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@Import(KafkaTestTopics.class)
@TestPropertySource(properties = "spring.kafka.listener.auto-startup=true")
public abstract class KafkaIntegrationTest extends BaseIntegrationTest {
}
