-- Copy of data owned by bazar-space, kept up to date from its events.
-- A change applies only if its updated_at is newer than the stored one.

create table membership_copy (
    space_id   bigint not null,
    user_id    uuid not null,
    updated_at timestamp with time zone not null,
    is_deleted boolean not null default false,
    primary key (space_id, user_id),
    constraint membership_copy_space_fk foreign key (space_id) references space_copy (space_id)
);
create index membership_copy_user_id on membership_copy (user_id);

comment on table membership_copy is 'Copy of space memberships owned by bazar-space: which users are members of which space';
comment on column membership_copy.space_id is 'Space id in bazar-space';
comment on column membership_copy.user_id is 'Member user id (Keycloak subject)';
comment on column membership_copy.updated_at is 'updatedAt of the last applied membership change; older changes are ignored';
comment on column membership_copy.is_deleted is
    'The user was removed from the space; the row stays to reject older events';
comment on constraint membership_copy_space_fk on membership_copy is 'Membership belongs to a stored space';
comment on index membership_copy_user_id is 'Lookup of all memberships of a user, e.g. to delete them on user.deleted';
