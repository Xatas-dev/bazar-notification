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
