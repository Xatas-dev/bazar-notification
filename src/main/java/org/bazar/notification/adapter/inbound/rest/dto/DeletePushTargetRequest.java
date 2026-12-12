package org.bazar.notification.adapter.inbound.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeletePushTargetRequest(
        @NotBlank
        @Size(max = 2048, message = "must be at most 2048 characters")
        String endpoint
) {
}
