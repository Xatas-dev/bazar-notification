package org.bazar.notification.infrastructure.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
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
                @NotBlank String userEvents,
                @NotBlank String chatMessageEvents
        ) {
        }
    }

    public record Jobs(@Valid @NotNull PendingMembership pendingMembership, @Valid @NotNull PushSender pushSender) {

        public record PendingMembership(boolean enabled, @NotNull Duration sweepInterval, @NotNull Duration ttl) {
        }

        public record PushSender(boolean enabled, @NotNull Duration interval) {
        }
    }

    public record Push(
            @NotNull Duration ttl,
            @NotNull Duration connectTimeout,
            @NotNull Duration requestTimeout,
            @Valid @NotNull Vapid vapid,
            @Valid @NotNull Endpoint endpoint,
            @Valid @NotNull Jobs jobs,
            @Valid @NotNull Urls urls
    ) {

        public record Urls(@NotBlank String space, @NotBlank String spaces, @NotBlank String chatMessage) {
        }

        public record Vapid(
                @NotBlank String publicKey,
                @NotBlank String privateKey,
                @NotBlank String subject,
                @NotNull @DurationMin(minutes = 1) @DurationMax(hours = 24) Duration jwtExpiresAfter
        ) {
        }

        public record Jobs(@NotNull Duration lockTimeout) {
        }

        public record Endpoint(@NotEmpty List<@NotBlank String> allowedHosts) {
        }
    }
}
