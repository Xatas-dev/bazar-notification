package org.bazar.notification.adapter.outbound.push.config;

import org.bazar.notification.application.push.port.out.PushServiceHostValidator;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class PushServiceHostValidatorAdapter implements PushServiceHostValidator {

    private static final Pattern HOST_NAME = Pattern.compile("[a-z0-9-]+(\\.[a-z0-9-]+)+");
    private static final String WILDCARD = "*.";
    private static final int HTTPS_PORT = 443;

    private final List<String> exactHosts;
    private final List<String> subdomainSuffixes;

    public PushServiceHostValidatorAdapter(AppProperties appProperties) {
        List<String> patterns = appProperties.push().endpoint().allowedHosts();
        if (patterns == null || patterns.isEmpty()) {
            throw new IllegalArgumentException("At least one push service host is required");
        }
        List<String> normalized = patterns.stream()
                .map(pattern -> pattern == null ? "" : pattern.strip().toLowerCase(Locale.ROOT))
                .toList();
        for (String pattern : normalized) {
            String host = pattern.startsWith(WILDCARD) ? pattern.substring(WILDCARD.length()) : pattern;
            if (!HOST_NAME.matcher(host).matches()) {
                throw new IllegalArgumentException("Invalid push service host pattern: '" + pattern + "'");
            }
        }
        this.exactHosts = normalized.stream().filter(pattern -> !pattern.startsWith(WILDCARD)).toList();
        this.subdomainSuffixes = normalized.stream().filter(pattern -> pattern.startsWith(WILDCARD))
                .map(pattern -> pattern.substring(1))
                .toList();
    }

    @Override
    public boolean isAllowed(String endpoint) {
        if (endpoint == null) {
            return false;
        }
        URI uri;
        try {
            uri = new URI(endpoint);
        } catch (URISyntaxException e) {
            return false;
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getRawUserInfo() != null || uri.getHost() == null
                || (uri.getPort() != -1 && uri.getPort() != HTTPS_PORT)) {
            return false;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return exactHosts.contains(host)
                || subdomainSuffixes.stream().anyMatch(suffix -> host.endsWith(suffix) && host.length() > suffix.length());
    }
}
