package org.bazar.notification.application.membership.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.membership.command.AddMemberCommand;
import org.bazar.notification.application.membership.command.RemoveMemberCommand;
import org.bazar.notification.application.membership.port.in.AddMemberUseCase;
import org.bazar.notification.application.membership.port.in.RemoveMemberUseCase;
import org.bazar.notification.application.membership.port.in.ResolvePendingMembershipEventsUseCase;
import org.bazar.notification.application.membership.port.out.PendingMembershipEventRepositoryPort;
import org.bazar.notification.application.shared.port.out.AppConfigProvider;
import org.bazar.notification.domain.membership.PendingMembershipEvent;
import org.bazar.notification.domain.shared.DateTimeHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResolvePendingMembershipEventsUseCaseImpl implements ResolvePendingMembershipEventsUseCase {

    private final PendingMembershipEventRepositoryPort pendingMembershipEventRepositoryPort;
    private final AddMemberUseCase addMemberUseCase;
    private final RemoveMemberUseCase removeMemberUseCase;
    private final AppConfigProvider appConfigProvider;

    @Override
    @Transactional
    public void execute() {
        List<PendingMembershipEvent> resolvable = pendingMembershipEventRepositoryPort.findResolvable(
                appConfigProvider.batchSize());
        resolvable.forEach(this::apply);
        if (!resolvable.isEmpty()) {
            log.debug("Applied {} pending membership events whose space got a row", resolvable.size());
        }
        int expired = pendingMembershipEventRepositoryPort.deleteCreatedBefore(
                DateTimeHelper.now().minus(appConfigProvider.pendingMembershipTtl()));
        if (expired > 0) {
            log.info("Dropped {} expired membership events: the UPDATE of their space did not come", expired);
        }
    }

    private void apply(PendingMembershipEvent event) {
        switch (event.change()) {
            case ADDED -> addMemberUseCase.execute(
                    new AddMemberCommand(event.spaceId(), event.userId(), event.updatedAt(), event.changedByUserId()));
            case REMOVED -> removeMemberUseCase.execute(
                    new RemoveMemberCommand(event.spaceId(), event.userId(), event.updatedAt(),
                            event.changedByUserId()));
        }
        pendingMembershipEventRepositoryPort.delete(event);
    }
}
