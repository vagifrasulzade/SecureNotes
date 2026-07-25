-- Note silindikdə ona bağlı sətirlər (versiyalar, paylaşımlar, publik linklər)
-- avtomatik silinsin deyə note_id FK-larını ON DELETE CASCADE edirik.

alter table note_versions
    drop constraint note_versions_note_id_fkey,
    add constraint note_versions_note_id_fkey
        foreign key (note_id) references notes (id) on delete cascade;

alter table note_share
    drop constraint note_share_note_id_fkey,
    add constraint note_share_note_id_fkey
        foreign key (note_id) references notes (id) on delete cascade;

alter table public_links
    drop constraint public_links_note_id_fkey,
    add constraint public_links_note_id_fkey
        foreign key (note_id) references notes (id) on delete cascade;
