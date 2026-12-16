package org.bazar.notification.adapter.outbound.settings.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SpaceSettingsEntityRepository extends ListCrudRepository<SpaceSettingsEntity, SpaceSettingsId> {

    @Query("select * from space_settings where space_id = :spaceId")
    List<SpaceSettingsEntity> findAllBySpaceId(@Param("spaceId") long spaceId);

    @Query("select * from space_settings where user_id = :userId")
    List<SpaceSettingsEntity> findAllByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query("""
            insert into space_settings (user_id, space_id, level, updated_at)
            values (:userId, :spaceId, :level, :updatedAt)
            on conflict (user_id, space_id) do update set level = excluded.level, updated_at = excluded.updated_at
            """)
    void upsert(@Param("userId") UUID userId,
                @Param("spaceId") long spaceId,
                @Param("level") String level,
                @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("delete from space_settings where space_id = :spaceId and user_id = :userId")
    void deleteBySpaceIdAndUserId(@Param("spaceId") long spaceId, @Param("userId") UUID userId);

    @Modifying
    @Query("delete from space_settings where space_id = :spaceId")
    void deleteAllBySpaceId(@Param("spaceId") long spaceId);

    @Modifying
    @Query("delete from space_settings where user_id = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
