package org.bazar.notification.adapter.outbound.config;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.shared.port.out.AppConfigProvider;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class AppConfigProviderAdapter implements AppConfigProvider {

    private final AppProperties appProperties;

    @Override
    public int batchSize() {
        return appProperties.batchSize();
    }

    @Override
    public Duration pendingMembershipTtl() {
        return appProperties.jobs().pendingMembership().ttl();
    }

    @Override
    public String vapidPublicKey() {
        return appProperties.push().vapid().publicKey();
    }
}
