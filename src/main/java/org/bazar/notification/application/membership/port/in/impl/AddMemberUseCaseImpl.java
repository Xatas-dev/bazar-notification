package org.bazar.notification.application.membership.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.membership.command.AddMemberCommand;
import org.bazar.notification.application.membership.port.in.AddMemberUseCase;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.application.membership.port.out.PendingMembershipEventRepositoryPort;
import org.bazar.notification.application.space.port.out.SpaceRepositoryPort;
import org.bazar.notification.domain.membership.Membership;
import org.bazar.notification.domain.membership.MembershipChange;
import org.bazar.notification.domain.membership.PendingMembershipEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddMemberUseCaseImpl implements AddMemberUseCase {

    private final SpaceRepositoryPort spaceRepositoryPort;
    private final MembershipRepositoryPort membershipRepositoryPort;
    private final PendingMembershipEventRepositoryPort pendingMembershipEventRepositoryPort;

    @Override
    @Transactional
    public void execute(AddMemberCommand command) {
        if (!spaceRepositoryPort.existsById(command.spaceId())) {
            pendingMembershipEventRepositoryPort.saveIfNewer(PendingMembershipEvent.create(command.spaceId(),
                    command.userId(), MembershipChange.ADDED, command.updatedAt()));
            log.warn("Space {} does not exist, adding user {} to pending queue", command.spaceId(), command.userId());
            return;
        }

        membershipRepositoryPort.saveIfNewer(
                Membership.added(command.spaceId(), command.userId(), command.updatedAt()));
        log.info("User {} added to space {}", command.userId(), command.spaceId());
    }
}
