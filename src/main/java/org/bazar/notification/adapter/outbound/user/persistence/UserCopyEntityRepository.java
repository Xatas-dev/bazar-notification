package org.bazar.notification.adapter.outbound.user.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface UserCopyEntityRepository extends ListCrudRepository<UserCopyEntity, UUID> {

    /** {@code save()} would issue an UPDATE for an entity with an assigned id, hence the explicit upsert. */
    @Modifying
    @Query("""
            insert into user_copy (user_id, display_name, avatar_url, updated_at)
            values (:userId, :displayName, :avatarUrl, :updatedAt)
            on conflict (user_id) do update
                set display_name = excluded.display_name,
                    avatar_url = excluded.avatar_url,
                    updated_at = excluded.updated_at
            """)
    void upsert(@Param("userId") UUID userId,
                @Param("displayName") String displayName,
                @Param("avatarUrl") String avatarUrl,
                @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("""
            insert into user_copy (user_id, display_name, avatar_url, updated_at)
            values (:userId, :displayName, :avatarUrl, :updatedAt)
            on conflict (user_id) do update
                set display_name = excluded.display_name,
                    avatar_url = excluded.avatar_url,
                    updated_at = excluded.updated_at
                where user_copy.updated_at < excluded.updated_at
            """)
    int upsertIfNewer(@Param("userId") UUID userId,
                      @Param("displayName") String displayName,
                      @Param("avatarUrl") String avatarUrl,
                      @Param("updatedAt") Instant updatedAt);
}
