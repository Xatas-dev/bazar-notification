package org.bazar.notification.adapter.inbound.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record PushTargetRequest(
        @NotNull
        @Size(max = 2048, message = "must be at most 2048 characters")
        @Pattern(regexp = "^https://\\S+$", message = "must be an https URL")
        @URL(protocol = "https", message = "must be an https URL")
        String endpoint,

        @NotNull
        @Valid
        Keys keys
) {

    private static final String BASE64URL = "^[A-Za-z0-9_-]+={0,2}$";

    public record Keys(
            @NotNull
            @Size(max = 256, message = "must be at most 256 characters")
            @Pattern(regexp = BASE64URL, message = "must be base64url")
            String p256dh,

            @NotNull
            @Size(max = 256, message = "must be at most 256 characters")
            @Pattern(regexp = BASE64URL, message = "must be base64url")
            String auth
    ) {
    }
}
