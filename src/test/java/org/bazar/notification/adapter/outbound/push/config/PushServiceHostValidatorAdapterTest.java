package org.bazar.notification.adapter.outbound.push.config;

import org.bazar.notification.infrastructure.config.AppProperties;
import org.bazar.notification.infrastructure.config.AppProperties.Push;
import org.bazar.notification.infrastructure.config.AppProperties.Push.Endpoint;
import org.bazar.notification.infrastructure.config.AppProperties.Push.Vapid;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class PushServiceHostValidatorAdapterTest {

    private final PushServiceHostValidatorAdapter validator = validator(List.of("fcm.googleapis.com", "*.push.apple.com"));

    @ParameterizedTest
    @ValueSource(strings = {
            "https://fcm.googleapis.com/fcm/send/dXJ0",
            "https://FCM.googleapis.com/fcm/send/dXJ0",
            "https://fcm.googleapis.com:443/fcm/send/dXJ0",
            "https://web.push.apple.com/QGuQyavXutnMH",
            "https://a.b.push.apple.com/QGuQyavXutnMH",
    })
    void isAllowed_pushServiceEndpoint(String endpoint) {
        assertThat(validator.isAllowed(endpoint)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://push.apple.com/x",                     // wildcard does not match the name itself
            "https://evilpush.apple.com/x",                 // not a subdomain
            "https://fcm.googleapis.com.evil.com/x",
            "https://evil.com/fcm.googleapis.com",
            "https://fcm.googleapis.com@evil.com/x",        // user info: the host is evil.com
            "https://user@fcm.googleapis.com/x",
            "https://fcm.googleapis.com:8443/x",
            "https://fcm.googleapis.com./x",                // trailing dot
            "http://fcm.googleapis.com/x",
            "https://127.0.0.1/x",
            "https://[::1]/x",
            "https://фцм.googleapis.com/x",
            "not a url",
            "",
    })
    void isAllowed_otherEndpoint_isFalse(String endpoint) {
        assertThat(validator.isAllowed(endpoint)).isFalse();
    }

    @Test
    void isAllowed_null_isFalse() {
        assertThat(validator.isAllowed(null)).isFalse();
    }

    @Test
    void patternsAreNormalized() {
        assertThat(validator(List.of(" FCM.googleapis.com ")).isAllowed("https://fcm.googleapis.com/x")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"*", "*.", "*.com.", "localhost", "fcm.*.com", "https://fcm.googleapis.com", " "})
    void invalidPattern_throws(String pattern) {
        assertThatIllegalArgumentException().isThrownBy(() -> validator(List.of(pattern)));
    }

    @Test
    void noPatterns_throws() {
        assertThatIllegalArgumentException().isThrownBy(() -> validator(List.of()));
    }

    private static PushServiceHostValidatorAdapter validator(List<String> allowedHosts) {
        return new PushServiceHostValidatorAdapter(
                new AppProperties(new Push(new Vapid("public-key"), new Endpoint(allowedHosts))));
    }
}
