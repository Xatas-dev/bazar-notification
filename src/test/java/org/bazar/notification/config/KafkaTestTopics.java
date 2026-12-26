package org.bazar.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@TestConfiguration(proxyBeanMethods = false)
public class KafkaTestTopics {

    @Bean
    NewTopic spaceEventsTopic(@Value("${app.kafka.topics.space-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic spaceMembershipEventsTopic(@Value("${app.kafka.topics.space-membership-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic chatMessageEventsTopic(@Value("${app.kafka.topics.chat-message-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic userEventsTopic(@Value("${app.kafka.topics.user-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}
