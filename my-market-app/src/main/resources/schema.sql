drop table if exists cart_items;
drop table if exists order_items;
drop table if exists carts;
drop table if exists orders;
drop table if exists items;

create table items(
    id bigserial primary key,
    title varchar(100) not null,
    description varchar(5000) not null,
    img_path varchar(500),
    price bigint not null,
    created_at timestamp with time zone not null default CURRENT_TIMESTAMP,
    modified_at timestamp with time zone not null default CURRENT_TIMESTAMP
);

create table carts(
    id bigserial primary key,
    created_at timestamp with time zone not null default CURRENT_TIMESTAMP
);

create table cart_items(
    cart_id bigint not null,
    item_id bigint not null,
    count int not null,
    primary key (cart_id, item_id),
    constraint fk_cart_items_link_cart foreign key (cart_id) references carts(id) on delete cascade,
    constraint fk_cart_items_link_item foreign key (item_id) references items(id) on delete cascade
);

create table orders(
    id bigserial primary key,
    total_sum bigint not null,
    created_at timestamp with time zone not null default CURRENT_TIMESTAMP
);

create table order_items(
    order_id bigint not null,
    item_id bigint not null,
    count int not null,
    primary key (order_id, item_id),
    constraint fk_order_items_link_order foreign key (order_id) references orders(id) on delete cascade,
    constraint fk_order_items_link_item foreign key (item_id) references items(id) on delete cascade
);


insert into items(title, description, img_path, price)
values
    ('Кирпич', 'Отличный кирпич', 'brick.png', 266),
    ('Черный носок', 'Очень крутой черный носок','black-sock.jpg', 111),
    ('Красный носок', 'Очень крутой красный носок','red-sock.jpg', 121),
    ('Резиновая утка', 'Желтая резиновая утка', 'duck.jpg', 176);