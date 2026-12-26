package org.bazar.notification.application.chat.port.in.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.application.chat.command.NotifyMessageCreatedCommand;
import org.bazar.notification.application.chat.port.in.NotifyMessageCreatedUseCase;
import org.bazar.notification.application.membership.port.out.MembershipRepositoryPort;
import org.bazar.notification.application.push.port.out.PushNotifierPort;
import org.bazar.notification.application.push.port.out.PushUrlResolverPort;
import org.bazar.notification.application.settings.port.out.SpaceSettingsRepositoryPort;
import org.bazar.notification.application.space.port.out.SpaceRepositoryPort;
import org.bazar.notification.application.user.port.out.UserRepositoryPort;
import org.bazar.notification.domain.membership.Membership;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.settings.NotificationLevel;
import org.bazar.notification.domain.settings.SpaceSettings;
import org.bazar.notification.domain.space.Space;
import org.bazar.notification.domain.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotifyMessageCreatedUseCaseImpl implements NotifyMessageCreatedUseCase {

    private final SpaceRepositoryPort spaceRepositoryPort;
    private final MembershipRepositoryPort membershipRepositoryPort;
    private final SpaceSettingsRepositoryPort spaceSettingsRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final PushNotifierPort pushNotifierPort;
    private final PushUrlResolverPort pushUrlResolverPort;

    @Override
    @Transactional
    public void execute(NotifyMessageCreatedCommand command) {
        Optional<Space> space = spaceRepositoryPort.findById(command.spaceId());
        if (space.isEmpty()) {
            log.warn("Space {} is not stored, message {} is not pushed", command.spaceId(), command.messageId());
            return;
        }
        List<UUID> recipientIds = findRecipientIds(command.spaceId(), command.authorId());
        if (recipientIds.isEmpty()) {
            return;
        }
        String authorName = resolveAuthorName(command);
        String url = pushUrlResolverPort.chatMessageUrl(command.spaceId());
        pushNotifierPort.pushAll(recipientIds.stream()
                .map(recipientId -> Push.chatMessage(recipientId, space.get(), authorName,
                        command.authorAvatarUrl(), command.content(), url))
                .toList());
        log.debug("Message {} of space {} is pushed to {} members", command.messageId(), command.spaceId(),
                recipientIds.size());
    }

    private List<UUID> findRecipientIds(long spaceId, UUID authorId) {
        Set<UUID> mutedUserIds = spaceSettingsRepositoryPort.findAllBySpaceId(spaceId).stream()
                .filter(settings -> settings.level() == NotificationLevel.NONE)
                .map(SpaceSettings::userId)
                .collect(Collectors.toSet());
        return membershipRepositoryPort.findAllActiveBySpaceId(spaceId).stream()
                .map(Membership::userId)
                .filter(userId -> !userId.equals(authorId) && !mutedUserIds.contains(userId))
                .toList();
    }

    private String resolveAuthorName(NotifyMessageCreatedCommand command) {
        if (command.authorName() != null) {
            return command.authorName();
        }
        return userRepositoryPort.findById(command.authorId()).map(User::displayName).orElse(null);
    }
}
