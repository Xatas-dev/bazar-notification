package org.bazar.notification.adapter.inbound.kafka.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type",
        visible = true, defaultImpl = SpaceEvent.Unknown.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = SpaceEvent.Updated.class, name = "UPDATE"),
        @JsonSubTypes.Type(value = SpaceEvent.Deleted.class, name = "DELETE"),
})
public sealed interface SpaceEvent {

    record Updated(@NotNull Long spaceId, @NotNull Instant updatedAt, @NotNull String name, String avatarUrl)
            implements SpaceEvent {
    }

    record Deleted(@NotNull Long spaceId, @NotNull Instant updatedAt) implements SpaceEvent {
    }

    record Unknown(String type) implements SpaceEvent {
    }
}
