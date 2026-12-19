package org.bazar.notification.adapter.outbound.push.url;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.PushUrlResolverPort;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class PushUrlResolverAdapter implements PushUrlResolverPort {

    private final AppProperties appProperties;

    @Override
    public String spaceUrl(long spaceId) {
        return expand(urls().space(), spaceId);
    }

    @Override
    public String spacesUrl() {
        return expand(urls().spaces());
    }

    private AppProperties.Push.Urls urls() {
        return appProperties.push().urls();
    }

    private static String expand(String template, Object... variables) {
        return UriComponentsBuilder.fromUriString(template).encode().buildAndExpand(variables).toUriString();
    }
}
