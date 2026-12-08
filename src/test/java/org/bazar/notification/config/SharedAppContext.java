package org.bazar.notification.config;

import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.stream.Stream;

/** Containers shared by all integration tests, started once per JVM. */
public final class SharedAppContext {

    public static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine")
            .withDatabaseName("testDb")
            .withUsername("test")
            .withPassword("test");

    public static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka-native:4.1.0");

    static {
        Startables.deepStart(Stream.of(POSTGRES, KAFKA)).join();
    }

    private SharedAppContext() {
    }
}
