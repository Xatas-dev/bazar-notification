package org.bazar.notification.adapter.outbound.push.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Only explicit queries: the {@code jsonb} payload must be cast to and from text, which generated CRUD
 * statements would not do.
 */
public interface PushJobEntityRepository extends Repository<PushJobEntity, Long> {

    String COLUMNS = "id, user_id, dedupe_key, cast(payload as text) as payload, created_at, updated_at, "
            + "next_attempt_at";

    /** @return id of the inserted job, or empty if {@code (user_id, dedupe_key)} already exists */
    @Query("""
            insert into push_jobs (user_id, dedupe_key, payload, created_at, updated_at, next_attempt_at)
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

    @Query("select " + COLUMNS + """
             from push_jobs
            where next_attempt_at <= :now
            order by next_attempt_at
            limit :limit
            for update skip locked
            """)
    List<PushJobEntity> lockDue(@Param("now") Instant now, @Param("limit") int limit);

    @Modifying
    @Query("update push_jobs set updated_at = :updatedAt, next_attempt_at = :nextAttemptAt where id = :id")
    void reschedule(@Param("id") long id,
                    @Param("updatedAt") Instant updatedAt,
                    @Param("nextAttemptAt") Instant nextAttemptAt);

    @Modifying
    @Query("delete from push_jobs where id = :id")
    void deleteById(@Param("id") long id);

    @Modifying
    @Query("delete from push_jobs where created_at < :threshold")
    int deleteCreatedBefore(@Param("threshold") Instant threshold);
}
