package org.bazar.notification.infrastructure.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;

@Validated
@ConfigurationProperties("app")
public record AppProperties(
        @Valid @NotNull Push push,
        @Valid @NotNull Kafka kafka,
        @Valid @NotNull Jobs jobs,
        @Positive int batchSize
) {

    public record Kafka(@Valid @NotNull Topics topics) {

        public record Topics(
                @NotBlank String spaceEvents,
                @NotBlank String spaceMembershipEvents,
                @NotBlank String userEvents
        ) {
        }
    }

    public record Jobs(@Valid @NotNull PendingMembership pendingMembership) {

        public record PendingMembership(boolean enabled, @NotNull Duration sweepInterval, @NotNull Duration ttl) {
        }
    }

    public record Push(
            @Valid @NotNull Vapid vapid,
            @Valid @NotNull Endpoint endpoint
    ) {

        public record Vapid(@NotBlank String publicKey) {
        }

        public record Endpoint(@NotEmpty List<@NotBlank String> allowedHosts) {
        }
    }
}
