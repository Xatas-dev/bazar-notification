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
            insert into push_job (user_id, payload, created_at, updated_at)
            values (:userId, cast(:payload as jsonb), :now, :now)
            """)
    void insert(@Param("userId") UUID userId, @Param("payload") String payload, @Param("now") Instant now);

    @Modifying
    @Query("""
            insert into push_job (user_id, payload, created_at, updated_at)
            select job.user_id, cast(job.payload as jsonb), :now, :now
            from unnest(:userIds, :payloads) as job (user_id, payload)
            """)
    void insertAll(@Param("userIds") UUID[] userIds, @Param("payloads") String[] payloads, @Param("now") Instant now);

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
            returning id, user_id, cast(payload as text) as payload, created_at, updated_at, locked_at
            """)
    List<PushJobEntity> lockNext(@Param("now") Instant now,
                                 @Param("lockExpiredBefore") Instant lockExpiredBefore,
                                 @Param("limit") int limit);

    @Modifying
    @Query("delete from push_job where id = any(:ids)")
    void deleteAllByIdIn(@Param("ids") Long[] ids);
}
