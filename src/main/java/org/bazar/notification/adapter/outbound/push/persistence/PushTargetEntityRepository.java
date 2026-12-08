package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PushTargetEntityRepository extends ListCrudRepository<PushTargetEntity, Long> {

    Optional<PushTargetEntity> findByDeviceId(UUID deviceId);

    List<PushTargetEntity> findAllByUserId(UUID userId);

    List<PushTargetEntity> findAllByUserIdIn(Collection<UUID> userIds);

    @Modifying
    @Query("delete from push_targets where endpoint = :endpoint")
    void deleteByEndpoint(@Param("endpoint") String endpoint);

    @Modifying
    @Query("delete from push_targets where user_id = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
