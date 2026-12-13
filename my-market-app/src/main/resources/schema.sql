drop table if exists items;

create table items(
    id bigserial primary key,
    title varchar(100) not null,
    description varchar(5000) not null,
    img_path varchar(500),
    price bigint not null,
    created_at timestamp with time zone not null default CURRENT_TIMESTAMP AT TIME ZONE 'UTC',
    modified_at timestamp with time zone not null default CURRENT_TIMESTAMP AT TIME ZONE 'UTC'
);


insert into items(title, description, price)
values
    ('Item 1', 'Desc for Item 1', 342),
    ('Item 2', 'Desc for Item 2',564),
    ('Item 3', 'Desc for Item 3', 192);