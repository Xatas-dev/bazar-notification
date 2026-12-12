package org.bazar.notification.infrastructure.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties("app")
public record AppProperties(
        @Valid @NotNull Push push
) {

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
