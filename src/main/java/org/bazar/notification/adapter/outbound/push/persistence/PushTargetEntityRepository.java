package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PushTargetEntityRepository extends ListCrudRepository<PushTargetEntity, Long> {

    List<PushTargetEntity> findAllByUserId(UUID userId);

    List<PushTargetEntity> findAllByUserIdIn(Collection<UUID> userIds);

    @Query("""
            insert into push_target (user_id, endpoint, p256dh, auth, user_agent, created_at, updated_at)
            values (:userId, :endpoint, :p256dh, :auth, :userAgent, :createdAt, :updatedAt)
            on conflict (endpoint) do update
                set user_id = excluded.user_id,
                    p256dh = excluded.p256dh,
                    auth = excluded.auth,
                    user_agent = excluded.user_agent,
                    updated_at = excluded.updated_at
            returning *
            """)
    default PushTargetEntity upsertByEndpoint(PushTargetEntity target) {
        return upsertByEndpoint(target.userId(), target.endpoint(), target.p256dh(), target.auth(),
                target.userAgent(), target.createdAt(), target.updatedAt());
    }

    @Query("""
            insert into push_target (user_id, endpoint, p256dh, auth, user_agent, created_at, updated_at)
            values (:userId, :endpoint, :p256dh, :auth, :userAgent, :createdAt, :updatedAt)
            on conflict (endpoint) do update
                set user_id = excluded.user_id,
                    p256dh = excluded.p256dh,
                    auth = excluded.auth,
                    user_agent = coalesce(excluded.user_agent, push_target.user_agent),
                    updated_at = excluded.updated_at
            returning *
            """)
    PushTargetEntity upsertByEndpoint(@Param("userId") UUID userId,
                                      @Param("endpoint") String endpoint,
                                      @Param("p256dh") String p256dh,
                                      @Param("auth") String auth,
                                      @Param("userAgent") String userAgent,
                                      @Param("createdAt") Instant createdAt,
                                      @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("delete from push_target where user_id = :userId and endpoint = :endpoint")
    void deleteByUserIdAndEndpoint(@Param("userId") UUID userId, @Param("endpoint") String endpoint);

    @Modifying
    @Query("delete from push_target where endpoint = :endpoint")
    void deleteByEndpoint(@Param("endpoint") String endpoint);

    @Modifying
    @Query("delete from push_target where user_id = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
