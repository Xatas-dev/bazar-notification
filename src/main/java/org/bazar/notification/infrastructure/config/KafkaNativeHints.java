package org.bazar.notification.infrastructure.config;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

/**
 * Native-image hints for Kafka SASL/SCRAM (used in k8s). JAAS instantiates the login module by the class name
 * in {@code sasl.jaas.config}, and the JCA provider creates the SASL client factory by name, both via reflection.
 */
@Configuration(proxyBeanMethods = false)
@ImportRuntimeHints(KafkaNativeHints.Registrar.class)
public class KafkaNativeHints {

    static class Registrar implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
            for (String type : new String[]{
                    "org.apache.kafka.common.security.scram.ScramLoginModule",
                    "org.apache.kafka.common.security.scram.internals.ScramSaslClient$ScramSaslClientFactory",
                    "org.apache.kafka.common.security.plain.PlainLoginModule",
            }) {
                hints.reflection().registerTypeIfPresent(classLoader, type,
                        MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS, MemberCategory.INVOKE_PUBLIC_METHODS);
            }
        }
    }
}
