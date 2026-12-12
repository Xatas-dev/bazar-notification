package org.bazar.notification.adapter.outbound.membership.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MembershipCopyEntityRepository extends ListCrudRepository<MembershipCopyEntity, MembershipCopyId> {

    @Query("select * from membership_copy where space_id = :spaceId")
    List<MembershipCopyEntity> findAllBySpaceId(@Param("spaceId") long spaceId);

    @Query("select * from membership_copy where user_id = :userId")
    List<MembershipCopyEntity> findAllByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query("""
            insert into membership_copy (space_id, user_id, updated_at)
            values (:spaceId, :userId, :updatedAt)
            on conflict (space_id, user_id) do update set updated_at = excluded.updated_at
            """)
    void upsert(@Param("spaceId") long spaceId, @Param("userId") UUID userId, @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Query("delete from membership_copy where space_id = :spaceId")
    void deleteAllBySpaceId(@Param("spaceId") long spaceId);

    @Modifying
    @Query("delete from membership_copy where user_id = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);
}
