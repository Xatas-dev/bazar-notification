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
