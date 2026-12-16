package org.bazar.notification.adapter.inbound.kafka;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.adapter.inbound.kafka.dto.UserEvent;
import org.bazar.notification.application.user.command.UpsertUserCommand;
import org.bazar.notification.application.user.port.in.UpsertUserUseCase;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding({UserEvent.class, UserEvent.Created.class, UserEvent.Unknown.class})
public class UserEventsConsumer {

    private final UpsertUserUseCase upsertUserUseCase;

    @KafkaListener(topics = "${app.kafka.topics.user-events}")
    public void consume(@Payload @Valid UserEvent event) {
        log.debug("Received user event {}", event);
        switch (event) {
            case UserEvent.Created e -> upsertUserUseCase.execute(
                    new UpsertUserCommand(e.userId(), e.displayName(), null, e.updatedAt()));
            case UserEvent.Unknown e -> log.warn("Unknown user event type {}, skipped", e.type());
        }
    }
}
