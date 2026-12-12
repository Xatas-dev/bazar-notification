package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PushJobEntityRepository extends Repository<PushJobEntity, Long> {

    @Query("""
            insert into push_job (user_id, dedupe_key, payload, created_at, updated_at, next_attempt_at)
            values (:userId, :dedupeKey, cast(:payload as jsonb), :createdAt, :updatedAt, :nextAttemptAt)
            on conflict (user_id, dedupe_key) do nothing
            returning id
            """)
    Optional<Long> insertIfAbsent(@Param("userId") UUID userId,
                                  @Param("dedupeKey") String dedupeKey,
                                  @Param("payload") String payload,
                                  @Param("createdAt") Instant createdAt,
                                  @Param("updatedAt") Instant updatedAt,
                                  @Param("nextAttemptAt") Instant nextAttemptAt);

    @Query("""
            select id, user_id, dedupe_key, cast(payload as text) as payload, created_at, updated_at, next_attempt_at
            from push_job
            where next_attempt_at <= :now
            order by next_attempt_at
            limit :limit
            for update skip locked
            """)
    List<PushJobEntity> lockDue(@Param("now") Instant now, @Param("limit") int limit);

    @Modifying
    @Query("update push_job set updated_at = :updatedAt, next_attempt_at = :nextAttemptAt where id = :id")
    void reschedule(@Param("id") long id,
                    @Param("updatedAt") Instant updatedAt,
                    @Param("nextAttemptAt") Instant nextAttemptAt);

    @Modifying
    @Query("delete from push_job where id = :id")
    void deleteById(@Param("id") long id);

    @Modifying
    @Query("delete from push_job where created_at < :threshold")
    int deleteCreatedBefore(@Param("threshold") Instant threshold);
}
