package org.bazar.notification.adapter.inbound.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum LevelDto {
    @JsonProperty("all") ALL,
    @JsonProperty("none") NONE
}
