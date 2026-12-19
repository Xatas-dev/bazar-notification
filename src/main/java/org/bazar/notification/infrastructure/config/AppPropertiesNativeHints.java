package org.bazar.notification.infrastructure.config;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

@Configuration(proxyBeanMethods = false)
@ImportRuntimeHints(AppPropertiesNativeHints.Registrar.class)
public class AppPropertiesNativeHints {

    static class Registrar implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
            register(hints, AppProperties.class);
        }

        private static void register(RuntimeHints hints, Class<?> type) {
            hints.reflection().registerType(type, MemberCategory.ACCESS_DECLARED_FIELDS,
                    MemberCategory.INVOKE_PUBLIC_METHODS, MemberCategory.INVOKE_DECLARED_CONSTRUCTORS);
            for (Class<?> nested : type.getDeclaredClasses()) {
                register(hints, nested);
            }
        }
    }
}
