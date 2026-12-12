package org.bazar.notification.adapter.outbound.push.config;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.VapidKeyProvider;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VapidKeyProviderAdapter implements VapidKeyProvider {

    private final AppProperties appProperties;

    @Override
    public String publicKey() {
        return appProperties.push().vapid().publicKey();
    }
}
