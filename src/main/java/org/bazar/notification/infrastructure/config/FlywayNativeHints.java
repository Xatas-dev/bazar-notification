package org.bazar.notification.infrastructure.config;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

/**
 * Includes migrations from the per-version folders ({@code db/migration/v<app version>/}) in the native image.
 * Spring Boot's own Flyway hint covers only files directly in {@code db/migration}.
 */
@Configuration(proxyBeanMethods = false)
@ImportRuntimeHints(FlywayNativeHints.Registrar.class)
public class FlywayNativeHints {

    static class Registrar implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
            hints.resources().registerPattern("db/migration/*/*.sql");
        }
    }
}
