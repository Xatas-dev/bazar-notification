package org.bazar.notification.utils;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.adapter.outbound.space.persistence.SpaceCopyEntityRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class SpaceCreator {

    private final SpaceCopyEntityRepository spaceCopyEntityRepository;

    /** Stores the space unless it is stored already. */
    public void create(long spaceId, Instant updatedAt) {
        if (!spaceCopyEntityRepository.existsById(spaceId)) {
            spaceCopyEntityRepository.upsert(spaceId, "Space " + spaceId, "https://bazar.test/avatars/" + spaceId + ".png", updatedAt);
        }
    }
}
