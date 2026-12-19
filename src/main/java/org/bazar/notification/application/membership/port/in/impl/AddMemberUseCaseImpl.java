package org.bazar.notification.application.membership.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.membership.command.AddMemberCommand;
import org.bazar.notification.application.membership.port.in.AddMemberUseCase;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.application.membership.port.out.PendingMembershipEventRepositoryPort;
import org.bazar.notification.application.push.port.out.PushNotifierPort;
import org.bazar.notification.application.push.port.out.PushUrlResolverPort;
import org.bazar.notification.application.space.port.out.SpaceRepositoryPort;
import org.bazar.notification.domain.membership.Membership;
import org.bazar.notification.domain.membership.MembershipChange;
import org.bazar.notification.domain.membership.PendingMembershipEvent;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.space.Space;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddMemberUseCaseImpl implements AddMemberUseCase {

    private final SpaceRepositoryPort spaceRepositoryPort;
    private final MembershipRepositoryPort membershipRepositoryPort;
    private final PendingMembershipEventRepositoryPort pendingMembershipEventRepositoryPort;
    private final PushNotifierPort pushNotifierPort;
    private final PushUrlResolverPort pushUrlResolverPort;

    @Override
    @Transactional
    public void execute(AddMemberCommand command) {
        Optional<Space> space = spaceRepositoryPort.findById(command.spaceId());
        if (space.isEmpty()) {
            pendingMembershipEventRepositoryPort.saveIfNewer(PendingMembershipEvent.create(command.spaceId(),
                    command.userId(), MembershipChange.ADDED, command.updatedAt(), command.addedByUserId()));
            log.warn("Space {} does not exist, adding user {} to pending queue", command.spaceId(), command.userId());
            return;
        }

        if (!membershipRepositoryPort.saveIfNewer(
                Membership.added(command.spaceId(), command.userId(), command.updatedAt()))) {
            log.debug("Adding user {} to space {} at {} is stale", command.userId(), command.spaceId(),
                    command.updatedAt());
            return;
        }
        log.info("User {} added to space {}", command.userId(), command.spaceId());
        if (!command.userId().equals(command.addedByUserId())) {
            pushNotifierPort.push(Push.addedToSpace(command.userId(), space.get().name(),
                    pushUrlResolverPort.spaceUrl(command.spaceId())));
        }
    }
}
