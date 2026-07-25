create table users (
    id            uuid                         primary key,
    email         varchar(200)                 not null unique,
    password_hash varchar(100)                 not null,
    username      varchar(100)                 not null unique,
    created_at    timestamp(6) with time zone
);

create table notes (
    id             uuid                         primary key,
    owner_id       uuid                         not null references users (id),
    title_ct       text                         not null,
    content_ct     text                         not null,
    version        integer                      not null,
    created_at     timestamp(6) with time zone  not null,
    updated_at     timestamp(6) with time zone  not null
);

create table note_versions (
    id             uuid                         primary key,
    note_id        uuid                         not null references notes (id),
    version_number integer                      not null,
    title_ct       text                         not null,
    content_ct     text                         not null,
    edited_by      uuid                         not null references users (id),
    created_at     timestamp(6) with time zone  not null
);

create table note_share (
    id           uuid                         primary key,
    note_id      uuid                         not null references notes (id),
    recipient_id uuid                         not null references users (id),
    permission   varchar(16)                  not null,
    expires_at   timestamp(6) with time zone,
    created_at   timestamp(6) with time zone  not null
);

create table public_links (
    id         uuid                         primary key,
    note_id    uuid                         not null references notes (id),
    token_hash varchar(64)                  not null,
    expires_at timestamp(6) with time zone,
    revoked    boolean                      not null,
    created_by uuid                         not null references users (id),
    created_at timestamp(6) with time zone  not null
);

create table audit_logs (
    id             uuid                         primary key,
    event_type     varchar(40)                  not null,
    note_id        uuid,
    actor_id       uuid,
    target_user_id uuid,
    details        varchar(512),
    created_at     timestamp(6) with time zone
);

create index idx_notes_owner            on notes (owner_id);
create index idx_note_versions_note     on note_versions (note_id);
create index idx_note_share_note        on note_share (note_id);
create index idx_note_share_recipient   on note_share (recipient_id);
create unique index idx_note_share_uniq on note_share (note_id, recipient_id);
create index idx_public_links_note      on public_links (note_id);
create index idx_public_links_token     on public_links (token_hash);
create index idx_audit_logs_note        on audit_logs (note_id);
