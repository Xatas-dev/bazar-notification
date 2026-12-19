create table push_job
(
    id         bigserial primary key,
    user_id    uuid not null,
    payload    jsonb not null,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    locked_at  timestamp with time zone
);

comment on table push_job is 'Queue of pushes to send to all devices of a user; a job is deleted once sent';
comment on column push_job.id is 'Generated id';
comment on column push_job.user_id is 'Recipient';
comment on column push_job.payload is 'What the device shows: title, body, tag, url';
comment on column push_job.created_at is 'When the job was queued';
comment on column push_job.updated_at is 'When a sender last took the job';
comment on column push_job.locked_at is 'When a sender took the job; other senders skip it until the lock times out. Null = free';
