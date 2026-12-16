package org.bazar.notification.adapter.inbound.kafka;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceEvent;
import org.bazar.notification.application.space.command.DeleteSpaceCommand;
import org.bazar.notification.application.space.command.UpdateSpaceCommand;
import org.bazar.notification.application.space.port.in.DeleteSpaceUseCase;
import org.bazar.notification.application.space.port.in.UpdateSpaceUseCase;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding({SpaceEvent.class, SpaceEvent.Updated.class,
        SpaceEvent.Deleted.class, SpaceEvent.Unknown.class})
public class SpaceEventsConsumer {

    private final UpdateSpaceUseCase updateSpaceUseCase;
    private final DeleteSpaceUseCase deleteSpaceUseCase;

    @KafkaListener(topics = "${app.kafka.topics.space-events}")
    public void consume(@Payload @Valid SpaceEvent event) {
        log.debug("Received space event {}", event);
        switch (event) {
            case SpaceEvent.Updated e -> updateSpaceUseCase.execute(
                    new UpdateSpaceCommand(e.spaceId(), e.name(), e.avatarUrl(), e.updatedAt()));
            case SpaceEvent.Deleted e -> deleteSpaceUseCase.execute(new DeleteSpaceCommand(e.spaceId(), e.updatedAt()));
            case SpaceEvent.Unknown e -> log.warn("Unknown space event type {}, skipped", e.type());
        }
    }
}
