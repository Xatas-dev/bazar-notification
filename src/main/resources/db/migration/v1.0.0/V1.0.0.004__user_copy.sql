-- Copy of data owned by bazar-persona, kept up to date from its events.
-- A change applies only if its updated_at is newer than the stored one. Deletes are hard.

create table user_copy (
    user_id      uuid primary key,
    display_name text not null,
    avatar_url   text,
    updated_at   timestamp with time zone not null
);

comment on table user_copy is 'Copy of users owned by bazar-persona, used to render notifications';
comment on column user_copy.user_id is 'User id (Keycloak subject)';
comment on column user_copy.display_name is 'Name shown to other users';
comment on column user_copy.avatar_url is 'URL of the active user avatar, null if the user has none';
comment on column user_copy.updated_at is 'updatedAt of the last applied bazar-persona change; older changes are ignored';
