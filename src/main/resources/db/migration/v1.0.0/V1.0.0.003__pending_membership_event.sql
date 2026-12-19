create table pending_membership_event (
    space_id           bigint not null,
    user_id            uuid not null,
    type               text not null check (type in ('ADDED', 'REMOVED')),
    updated_at         timestamp with time zone not null,
    changed_by_user_id uuid not null,
    created_at         timestamp with time zone not null,
    primary key (space_id, user_id)
);
create index pending_membership_event_created_at on pending_membership_event (created_at);

comment on table pending_membership_event is
    'Membership events of spaces with no row yet; applied by a job once the space row appears, dropped when expired';
comment on column pending_membership_event.space_id is 'Space id in bazar-space';
comment on column pending_membership_event.user_id is 'Member user id (Keycloak subject)';
comment on column pending_membership_event.type is 'ADDED or REMOVED; only the newest event of a membership is kept';
comment on column pending_membership_event.updated_at is 'updatedAt of the event';
comment on column pending_membership_event.changed_by_user_id is
    'Who added or removed the member: addedByUserId or removedByUserId of the event';
comment on column pending_membership_event.created_at is
    'When the event was stored; dropped once older than the configured TTL if its space still has no row';
comment on index pending_membership_event_created_at is 'Expired events, for the job';
