-- Copies of data owned by other services (bazar-space, bazar-persona), kept up to date from their events.
-- A change applies only if its updated_at is newer than the stored one. Deletes are hard.

create table space_copy (
    space_id   bigint primary key,
    name       text not null,
    avatar_url text,
    updated_at timestamp with time zone not null
);

comment on table space_copy is 'Copy of spaces owned by bazar-space';
comment on column space_copy.space_id is 'Space id in bazar-space';
comment on column space_copy.name is 'Space name';
comment on column space_copy.avatar_url is 'URL of the active space avatar, null if the space has none';
comment on column space_copy.updated_at is 'updatedAt of the last applied bazar-space change; older changes are ignored';

create table membership_copy (
    space_id   bigint not null,
    user_id    uuid not null,
    updated_at timestamp with time zone not null,
    primary key (space_id, user_id)
);
create index membership_copy_user_id on membership_copy (user_id);

comment on table membership_copy is 'Copy of space memberships owned by bazar-space: which users are members of which space';
comment on column membership_copy.space_id is 'Space id in bazar-space';
comment on column membership_copy.user_id is 'Member user id (Keycloak subject)';
comment on column membership_copy.updated_at is 'updatedAt of the last applied membership change; older changes are ignored';
comment on index membership_copy_user_id is 'Lookup of all memberships of a user, e.g. to delete them on user.deleted';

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

create table space_settings (
    user_id    uuid not null,
    space_id   bigint not null,
    level text not null check (level in ('ALL', 'NONE')),
    updated_at timestamp with time zone not null default now(),
    primary key (user_id, space_id),
    constraint space_settings_membership_fk
        foreign key (space_id, user_id) references membership_copy (space_id, user_id)
);

comment on table space_settings is 'Notification settings of a user for a space; no row means level ALL';
comment on column space_settings.user_id is 'User the settings belong to';
comment on column space_settings.space_id is 'Space the settings apply to';
comment on column space_settings.level is 'Which notifications of the space the user receives: ALL or NONE (later: MENTIONS)';
comment on column space_settings.updated_at is 'When the user last changed the settings';
comment on constraint space_settings_membership_fk on space_settings is
    'Settings belong to a membership; delete them before the membership';

create table push_target
(
    id         bigint generated always as identity primary key,
    user_id    uuid                     not null,
    endpoint   text                     not null unique,
    p256dh     text                     not null,
    auth       text                     not null,
    user_agent text,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now()
);
create index push_target_user_id on push_target (user_id);

comment on table push_target is 'Web Push subscriptions: one row per browser profile or installed PWA';
comment on column push_target.id is 'Generated id';
comment on column push_target.user_id is 'User the subscription delivers to; moves to another user when the account on the device changes';
comment on column push_target.endpoint is 'Push service URL of the subscription; identifies the subscription';
comment on column push_target.p256dh is 'Public key of the subscription, used to encrypt the payload';
comment on column push_target.auth is 'Auth secret of the subscription, used to encrypt the payload';
comment on column push_target.user_agent is 'User-Agent of the subscribing browser, for display and diagnostics';
comment on column push_target.created_at is 'When the subscription was first stored';
comment on column push_target.updated_at is 'Time of the last PUT from the client';
comment on index push_target_user_id is 'Lookup of all subscriptions of a user when sending';

create table push_job
(
    id              bigserial primary key,
    user_id         uuid not null,
    dedupe_key      text not null,
    payload         jsonb not null,
    created_at      timestamp with time zone not null default now(),
    updated_at      timestamp with time zone not null default now(),
    next_attempt_at timestamp with time zone not null default now(),
    unique (user_id, dedupe_key)
);
create index push_job_due on push_job (next_attempt_at);

comment on table push_job is 'Queue of pushes to send to all devices of a user; a job is deleted once sent or expired';
comment on column push_job.id is 'Generated id';
comment on column push_job.user_id is 'Recipient';
comment on column push_job.dedupe_key is 'Key of the notification; the same key is queued only once per user';
comment on column push_job.payload is 'What the device shows: title, body, tag, url';
comment on column push_job.created_at is 'When the job was queued; it expires at created_at + push TTL';
comment on column push_job.updated_at is 'Time of the last attempt or reschedule';
comment on column push_job.next_attempt_at is 'When the job is due for the next attempt';
comment on index push_job_due is 'Jobs by due time, for the sender';
