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
