package org.bazar.notification.application.membership.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.membership.command.RemoveMemberCommand;
import org.bazar.notification.application.membership.port.in.RemoveMemberUseCase;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.application.membership.port.out.PendingMembershipEventRepositoryPort;
import org.bazar.notification.application.push.port.out.PushNotifierPort;
import org.bazar.notification.application.push.port.out.PushUrlResolverPort;
import org.bazar.notification.application.settings.port.out.SpaceSettingsRepositoryPort;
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
public class RemoveMemberUseCaseImpl implements RemoveMemberUseCase {

    private final SpaceRepositoryPort spaceRepositoryPort;
    private final MembershipRepositoryPort membershipRepositoryPort;
    private final SpaceSettingsRepositoryPort spaceSettingsRepositoryPort;
    private final PendingMembershipEventRepositoryPort pendingMembershipEventRepositoryPort;
    private final PushNotifierPort pushNotifierPort;
    private final PushUrlResolverPort pushUrlResolverPort;

    @Override
    @Transactional
    public void execute(RemoveMemberCommand command) {
        Optional<Space> space = spaceRepositoryPort.findById(command.spaceId());
        if (space.isEmpty()) {
            pendingMembershipEventRepositoryPort.saveIfNewer(PendingMembershipEvent.create(command.spaceId(),
                    command.userId(), MembershipChange.REMOVED, command.updatedAt(), command.removedByUserId()));
            log.info("Space {} is not stored, removing user {} saved as pending", command.spaceId(), command.userId());
            return;
        }
        if (!membershipRepositoryPort.saveIfNewer(
                Membership.removed(command.spaceId(), command.userId(), command.updatedAt()))) {
            log.debug("Removing user {} from space {} at {} is stale", command.userId(), command.spaceId(),
                    command.updatedAt());
            return;
        }
        spaceSettingsRepositoryPort.deleteBySpaceIdAndUserId(command.spaceId(), command.userId());
        log.info("User {} removed from space {}", command.userId(), command.spaceId());
        if (!command.userId().equals(command.removedByUserId())) {
            pushNotifierPort.push(Push.removedFromSpace(command.userId(), space.get().name(),
                    pushUrlResolverPort.spacesUrl()));
        }
    }
}
