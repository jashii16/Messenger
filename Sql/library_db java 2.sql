create database if not exists messenger;
create database if not exists messenger_test;

use messenger;

create table if not exists users (
    id int auto_increment primary key,
    username varchar(30) not null unique,
    password varchar(100) not null,
    created_at datetime not null default current_timestamp
);

create table if not exists rooms (
    id int auto_increment primary key,
    name varchar(30) not null unique,
    created_at datetime not null default current_timestamp
);

create table if not exists messages (
    id int auto_increment primary key,
    sender_id int not null,
    room_id int null,
    receiver_id int null,
    text varchar(500) not null,
    sent_at datetime not null default current_timestamp,
    constraint chk_room_or_receiver check ((room_id is null) <> (receiver_id is null)),
    constraint fk_msg_sender foreign key (sender_id) references users(id) on delete restrict,
    constraint fk_msg_room foreign key (room_id) references rooms(id) on delete restrict,
    constraint fk_msg_receiver foreign key (receiver_id) references users(id) on delete restrict
);

insert ignore into rooms (name) values ('general');

use messenger_test;

create table if not exists users (
    id int auto_increment primary key,
    username varchar(30) not null unique,
    password varchar(100) not null,
    created_at datetime not null default current_timestamp
);

create table if not exists rooms (
    id int auto_increment primary key,
    name varchar(30) not null unique,
    created_at datetime not null default current_timestamp
);

create table if not exists messages (
    id int auto_increment primary key,
    sender_id int not null,
    room_id int null,
    receiver_id int null,
    text varchar(500) not null,
    sent_at datetime not null default current_timestamp,
    constraint chk_room_or_receiver_test check ((room_id is null) <> (receiver_id is null)),
    constraint fk_msg_sender_test foreign key (sender_id) references users(id) on delete restrict,
    constraint fk_msg_room_test foreign key (room_id) references rooms(id) on delete restrict,
    constraint fk_msg_receiver_test foreign key (receiver_id) references users(id) on delete restrict
);

insert ignore into rooms (name) values ('general');