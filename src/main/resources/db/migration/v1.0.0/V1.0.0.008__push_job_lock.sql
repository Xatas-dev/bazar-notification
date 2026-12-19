alter table push_job
    drop column next_attempt_at,
    add column locked_at timestamp with time zone;

comment on column push_job.updated_at is 'When a sender last took the job';
comment on column push_job.locked_at is 'When a sender took the job; other senders skip it until the lock times out. Null = free';
