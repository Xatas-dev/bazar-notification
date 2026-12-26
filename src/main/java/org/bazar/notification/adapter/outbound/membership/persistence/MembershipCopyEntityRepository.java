package org.bazar.notification.adapter.outbound.membership.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipCopyEntityRepository extends ListCrudRepository<MembershipCopyEntity, MembershipCopyId> {

    @Query("""
            select m.* from membership_copy m
            join space_copy s on s.space_id = m.space_id
            where m.space_id = :spaceId and m.user_id = :userId and not m.is_deleted and not s.is_deleted
            """)
    Optional<MembershipCopyEntity> findActiveBySpaceIdAndUserIdJoiningSpace(@Param("spaceId") long spaceId, @Param("userId") UUID userId);

    @Query("""
            select m.* from membership_copy m
            join space_copy s on s.space_id = m.space_id
            where m.user_id = :userId and not m.is_deleted and not s.is_deleted
            """)
    List<MembershipCopyEntity> findAllActiveByUserIdJoiningSpace(@Param("userId") UUID userId);

    @Query("""
            select m.* from membership_copy m
            join space_copy s on s.space_id = m.space_id
            where m.space_id = :spaceId and not m.is_deleted and not s.is_deleted
            """)
    List<MembershipCopyEntity> findAllActiveBySpaceIdJoiningSpace(@Param("spaceId") long spaceId);

    @Modifying
    @Query("""
            insert into membership_copy (space_id, user_id, updated_at)
            values (:spaceId, :userId, :updatedAt)
            on conflict (space_id, user_id) do update set updated_at = excluded.updated_at
            """)
    void upsert(@Param("spaceId") long spaceId, @Param("userId") UUID userId, @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("""
            insert into membership_copy (space_id, user_id, updated_at, is_deleted)
            values (:spaceId, :userId, :updatedAt, :deleted)
            on conflict (space_id, user_id) do update
                set updated_at = excluded.updated_at, is_deleted = excluded.is_deleted
                where membership_copy.updated_at < excluded.updated_at
            """)
    int upsertIfNewer(@Param("spaceId") long spaceId,
                      @Param("userId") UUID userId,
                      @Param("updatedAt") Instant updatedAt,
                      @Param("deleted") boolean deleted);

    @Modifying
    @Query("""
            update membership_copy set is_deleted = true, updated_at = :updatedAt
            where space_id = :spaceId and updated_at < :updatedAt
            """)
    int markAllDeletedBySpaceIdIfNewer(@Param("spaceId") long spaceId, @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("delete from membership_copy where user_id = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
