package org.bazar.notification.adapter.inbound.kafka;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.adapter.inbound.kafka.dto.SpaceMembershipEvent;
import org.bazar.notification.application.membership.command.AddMemberCommand;
import org.bazar.notification.application.membership.command.RemoveMemberCommand;
import org.bazar.notification.application.membership.port.in.AddMemberUseCase;
import org.bazar.notification.application.membership.port.in.RemoveMemberUseCase;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding({SpaceMembershipEvent.class, SpaceMembershipEvent.MemberAdded.class,
        SpaceMembershipEvent.MemberRemoved.class, SpaceMembershipEvent.Unknown.class})
public class SpaceMembershipEventsConsumer {

    private final AddMemberUseCase addMemberUseCase;
    private final RemoveMemberUseCase removeMemberUseCase;

    @KafkaListener(topics = "${app.kafka.topics.space-membership-events}")
    public void consume(@Payload @Valid SpaceMembershipEvent event) {
        log.debug("Received membership event {}", event);
        switch (event) {
            case SpaceMembershipEvent.MemberAdded e ->
                    addMemberUseCase.execute(
                            new AddMemberCommand(e.spaceId(), e.userId(), e.updatedAt(), e.addedByUserId()));
            case SpaceMembershipEvent.MemberRemoved e ->
                    removeMemberUseCase.execute(
                            new RemoveMemberCommand(e.spaceId(), e.userId(), e.updatedAt(), e.removedByUserId()));
            case SpaceMembershipEvent.Unknown e -> log.warn("Unknown membership event type {}, skipped", e.type());
        }
    }
}
