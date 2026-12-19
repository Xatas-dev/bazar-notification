package org.bazar.notification.adapter.inbound.kafka.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type",
        visible = true, defaultImpl = SpaceMembershipEvent.Unknown.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = SpaceMembershipEvent.MemberAdded.class, name = "MEMBER_ADDED"),
        @JsonSubTypes.Type(value = SpaceMembershipEvent.MemberRemoved.class, name = "MEMBER_REMOVED"),
})
public sealed interface SpaceMembershipEvent {

    record MemberAdded(@NotNull Long spaceId, @NotNull UUID userId, @NotNull Instant updatedAt,
                       @NotNull UUID addedByUserId) implements SpaceMembershipEvent {
    }

    record MemberRemoved(@NotNull Long spaceId, @NotNull UUID userId, @NotNull Instant updatedAt,
                         @NotNull UUID removedByUserId) implements SpaceMembershipEvent {
    }

    record Unknown(String type) implements SpaceMembershipEvent {
    }
}
