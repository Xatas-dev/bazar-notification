-- Copy of data owned by bazar-space, kept up to date from its events.
-- A change applies only if its updated_at is newer than the stored one.

create table space_copy (
    space_id   bigint primary key,
    name       text,
    avatar_url text,
    updated_at timestamp with time zone not null,
    is_deleted boolean not null default false
);

comment on table space_copy is 'Copy of spaces owned by bazar-space';
comment on column space_copy.space_id is 'Space id in bazar-space';
comment on column space_copy.name is 'Space name; null only for a space deleted before its first UPDATE came';
comment on column space_copy.avatar_url is 'URL of the active space avatar, null if the space has none';
comment on column space_copy.updated_at is 'updatedAt of the last applied bazar-space change; older changes are ignored';
comment on column space_copy.is_deleted is 'The space was deleted in bazar-space; the row stays to reject older events';
