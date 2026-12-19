package org.bazar.notification.adapter.outbound.membership.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PendingMembershipEventEntityRepository
        extends ListCrudRepository<PendingMembershipEventEntity, MembershipCopyId> {

    @Modifying
    @Query("""
            insert into pending_membership_event (space_id, user_id, type, updated_at, changed_by_user_id, created_at)
            values (:spaceId, :userId, :type, :updatedAt, :changedByUserId, :createdAt)
            on conflict (space_id, user_id) do update
                set type = excluded.type,
                    updated_at = excluded.updated_at,
                    changed_by_user_id = excluded.changed_by_user_id,
                    created_at = excluded.created_at
                where pending_membership_event.updated_at < excluded.updated_at
            """)
    void upsertIfNewer(@Param("spaceId") long spaceId,
                       @Param("userId") UUID userId,
                       @Param("type") String type,
                       @Param("updatedAt") Instant updatedAt,
                       @Param("changedByUserId") UUID changedByUserId,
                       @Param("createdAt") Instant createdAt);

    @Query("""
            select * from pending_membership_event p
            where exists (select 1 from space_copy s where s.space_id = p.space_id)
            limit :limit
            """)
    List<PendingMembershipEventEntity> findResolvable(@Param("limit") int limit);

    @Modifying
    @Query("""
            delete from pending_membership_event
            where space_id = :spaceId and user_id = :userId and updated_at = :updatedAt
            """)
    void deleteIfUnchanged(@Param("spaceId") long spaceId,
                           @Param("userId") UUID userId,
                           @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("""
            delete from pending_membership_event p
            where p.created_at <= :threshold
              and not exists (select 1 from space_copy s where s.space_id = p.space_id)
            """)
    int deleteCreatedBefore(@Param("threshold") Instant threshold);
}
