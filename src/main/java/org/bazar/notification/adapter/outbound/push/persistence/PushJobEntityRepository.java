package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PushJobEntityRepository extends Repository<PushJobEntity, Long> {

    @Modifying
    @Query("""
            insert into push_job (user_id, dedupe_key, payload, created_at, updated_at)
            values (:userId, :dedupeKey, cast(:payload as jsonb), :now, :now)
            on conflict (user_id, dedupe_key) do nothing
            """)
    int insertIfAbsent(@Param("userId") UUID userId,
                       @Param("dedupeKey") String dedupeKey,
                       @Param("payload") String payload,
                       @Param("now") Instant now);

    @Query("""
            update push_job
            set locked_at = :now,
                updated_at = :now
            where id in (select id
                         from push_job
                         where locked_at is null or locked_at < :lockExpiredBefore
                         order by id
                         limit :limit
                         for update skip locked)
            returning id, user_id, dedupe_key, cast(payload as text) as payload, created_at, updated_at, locked_at
            """)
    List<PushJobEntity> lockNext(@Param("now") Instant now,
                                 @Param("lockExpiredBefore") Instant lockExpiredBefore,
                                 @Param("limit") int limit);

    @Modifying
    @Query("delete from push_job where id = any(:ids)")
    void deleteAllByIdIn(@Param("ids") Long[] ids);
}
