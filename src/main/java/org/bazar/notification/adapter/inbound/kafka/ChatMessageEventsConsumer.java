package org.bazar.notification.adapter.inbound.kafka;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.adapter.inbound.kafka.dto.ChatMessageEvent;
import org.bazar.notification.application.chat.command.NotifyMessageCreatedCommand;
import org.bazar.notification.application.chat.port.in.NotifyMessageCreatedUseCase;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding({ChatMessageEvent.class, ChatMessageEvent.Created.class,
        ChatMessageEvent.Unknown.class, ChatMessageEvent.Author.class})
public class ChatMessageEventsConsumer {

    private final NotifyMessageCreatedUseCase notifyMessageCreatedUseCase;

    @KafkaListener(topics = "${app.kafka.topics.chat-message-events}", properties = "auto.offset.reset=latest")
    public void consume(@Payload @Valid ChatMessageEvent event) {
        switch (event) {
            case ChatMessageEvent.Created e -> {
                log.debug("Received message {} created in space {}", e.messageId(), e.spaceId());
                notifyMessageCreatedUseCase.execute(new NotifyMessageCreatedCommand(e.spaceId(), e.messageId(),
                        e.author().id(), e.author().displayName(), e.author().avatarUrl(), e.content()));
            }
            case ChatMessageEvent.Unknown e -> log.warn("Unknown chat message event type {}, skipped", e.type());
        }
    }
}
