package org.bazar.notification.adapter.inbound.kafka.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type",
        visible = true, defaultImpl = ChatMessageEvent.Unknown.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ChatMessageEvent.Created.class, name = "CREATED"),
})
public sealed interface ChatMessageEvent {

    record Created(@NotNull Long spaceId, @NotNull Long messageId, @Valid @NotNull Author author, String content)
            implements ChatMessageEvent {
    }

    record Unknown(String type) implements ChatMessageEvent {
    }

    record Author(@NotNull UUID id, String displayName, String avatarUrl) {
    }
}
