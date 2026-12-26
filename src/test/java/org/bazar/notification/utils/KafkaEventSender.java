package org.bazar.notification.utils;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceEvent;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceMembershipEvent;
import org.bazar.notification.adapter.inbound.kafka.dto.UserEvent;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class KafkaEventSender {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final AppProperties appProperties;

    public void send(SpaceEvent event) {
        String key = switch (event) {
            case SpaceEvent.Updated e -> e.spaceId().toString();
            case SpaceEvent.Deleted e -> e.spaceId().toString();
            case SpaceEvent.Unknown e -> e.type();
        };
        send(topics().spaceEvents(), key, jsonMapper.writeValueAsString(event));
    }

    public void send(SpaceMembershipEvent event) {
        String key = switch (event) {
            case SpaceMembershipEvent.MemberAdded e -> e.spaceId() + ":" + e.userId();
            case SpaceMembershipEvent.MemberRemoved e -> e.spaceId() + ":" + e.userId();
            case SpaceMembershipEvent.Unknown e -> e.type();
        };
        send(topics().spaceMembershipEvents(), key, jsonMapper.writeValueAsString(event));
    }

    public void send(UserEvent event) {
        String key = switch (event) {
            case UserEvent.Created e -> e.userId().toString();
            case UserEvent.Unknown e -> e.type();
        };
        send(topics().userEvents(), key, jsonMapper.writeValueAsString(event));
    }

    /** For messages a DTO cannot express: broken JSON, missing fields, unknown types. */
    public void sendRawSpaceEvent(String value) {
        send(topics().spaceEvents(), "raw", value);
    }

    /** For messages a DTO cannot express: broken JSON, missing fields, unknown types. */
    public void sendRawUserEvent(String value) {
        send(topics().userEvents(), "raw", value);
    }

    public void sendRawChatMessageEvent(String value) {
        send(topics().chatMessageEvents(), "raw", value);
    }

    private AppProperties.Kafka.Topics topics() {
        return appProperties.kafka().topics();
    }

    private void send(String topic, String key, String value) {
        try {
            kafkaTemplate.send(topic, key, value).get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new IllegalStateException("Send to " + topic + " failed", e);
        }
    }
}
