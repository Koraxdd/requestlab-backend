CREATE TABLE collections
(
    id         uuid primary key      default gen_random_uuid(),
    user_id    uuid         not null,
    name       varchar(100) not null,
    created_at timestamptz  not null default now(),
    updated_at timestamptz  not null default now(),

    constraint fk_collections_user
        foreign key (user_id)
            references users (id)
            on delete cascade,

    constraint uq_collections_user_name
        unique (user_id, name)
);