package org.bazar.notification.application.user.port.out;

import org.bazar.notification.domain.user.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    Optional<User> findById(UUID userId);

    List<User> findAllByIds(Collection<UUID> userIds);

    /** Inserts the user or overwrites the stored one. */
    User save(User user);

    boolean saveIfNewer(User user);

    void deleteById(UUID userId);
}
