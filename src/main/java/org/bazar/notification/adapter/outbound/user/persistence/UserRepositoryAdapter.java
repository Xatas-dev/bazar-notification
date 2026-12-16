package org.bazar.notification.adapter.outbound.user.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.user.port.out.UserRepositoryPort;
import org.bazar.notification.domain.user.User;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserCopyEntityRepository userCopyEntityRepository;
    private final UserPersistenceMapper userPersistenceMapper;

    @Override
    public Optional<User> findById(UUID userId) {
        return userCopyEntityRepository.findById(userId).map(userPersistenceMapper::toDomain);
    }

    @Override
    public List<User> findAllByIds(Collection<UUID> userIds) {
        return userCopyEntityRepository.findAllById(userIds).stream()
                .map(userPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public User save(User user) {
        userCopyEntityRepository.upsert(user.userId(), user.displayName(), user.avatarUrl(), user.updatedAt());
        return user;
    }

    @Override
    public boolean saveIfNewer(User user) {
        return userCopyEntityRepository.upsertIfNewer(user.userId(), user.displayName(), user.avatarUrl(),
                user.updatedAt()) > 0;
    }

    @Override
    public void deleteById(UUID userId) {
        userCopyEntityRepository.deleteById(userId);
    }
}
