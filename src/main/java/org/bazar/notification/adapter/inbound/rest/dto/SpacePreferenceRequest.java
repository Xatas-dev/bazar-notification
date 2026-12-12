package org.bazar.notification.adapter.inbound.rest.dto;

import jakarta.validation.constraints.NotNull;

public record SpacePreferenceRequest(@NotNull LevelDto level) {
}
