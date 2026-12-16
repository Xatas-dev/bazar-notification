package org.bazar.notification.adapter.inbound.kafka.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type",
        visible = true, defaultImpl = UserEvent.Unknown.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = UserEvent.Created.class, name = "CREATE"),
})
public sealed interface UserEvent {

    record Created(@NotNull UUID userId, @NotNull Instant updatedAt, @NotNull String displayName)
            implements UserEvent {
    }

    record Unknown(String type) implements UserEvent {
    }
}
