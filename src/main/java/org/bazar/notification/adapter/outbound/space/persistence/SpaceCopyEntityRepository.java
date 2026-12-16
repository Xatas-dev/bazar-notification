package org.bazar.notification.adapter.outbound.space.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface SpaceCopyEntityRepository extends ListCrudRepository<SpaceCopyEntity, Long> {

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

    @Modifying
    @Query("""
            insert into space_copy (space_id, name, avatar_url, updated_at, is_deleted)
            values (:spaceId, :name, :avatarUrl, :updatedAt, false)
            on conflict (space_id) do update
                set name = excluded.name,
                    avatar_url = excluded.avatar_url,
                    updated_at = excluded.updated_at,
                    is_deleted = false
                where space_copy.updated_at < excluded.updated_at
            """)
    int upsertIfNewer(@Param("spaceId") long spaceId,
                      @Param("name") String name,
                      @Param("avatarUrl") String avatarUrl,
                      @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("""
            insert into space_copy (space_id, updated_at, is_deleted)
            values (:spaceId, :updatedAt, true)
            on conflict (space_id) do update
                set updated_at = excluded.updated_at, is_deleted = true
                where space_copy.updated_at < excluded.updated_at
            """)
    int markDeletedIfNewer(@Param("spaceId") long spaceId, @Param("updatedAt") Instant updatedAt);
}
