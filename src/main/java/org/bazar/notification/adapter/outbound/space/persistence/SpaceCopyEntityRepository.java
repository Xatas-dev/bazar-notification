package org.bazar.notification.adapter.outbound.space.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface SpaceCopyEntityRepository extends ListCrudRepository<SpaceCopyEntity, Long> {

    /** Transaction-scoped Postgres advisory lock keyed by the space id; released on commit or rollback. */
    @Query("select pg_advisory_xact_lock(:spaceId) is not null")
    boolean lock(@Param("spaceId") long spaceId);

    /** {@code save()} would issue an UPDATE for an entity with an assigned id, hence the explicit upsert. */
    @Modifying
    @Query("""
            insert into space_copy (space_id, name, avatar_url, updated_at)
            values (:spaceId, :name, :avatarUrl, :updatedAt)
            on conflict (space_id) do update
                set name = excluded.name, avatar_url = excluded.avatar_url, updated_at = excluded.updated_at
            """)
    void upsert(@Param("spaceId") long spaceId,
                @Param("name") String name,
                @Param("avatarUrl") String avatarUrl,
                @Param("updatedAt") Instant updatedAt);
}
