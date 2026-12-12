package org.bazar.notification.adapter.inbound.rest.dto;

import java.time.Instant;

public record PushTargetResponse(String endpoint, Instant createdAt, Instant updatedAt) {
}
