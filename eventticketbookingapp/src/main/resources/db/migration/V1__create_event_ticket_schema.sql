create table if not exists events (
    id bigint auto_increment primary key,
    name varchar(255) not null,
    description varchar(2000),
    location varchar(255) not null,
    event_date_time datetime(6) not null,
    ticket_price decimal(12,2) not null,
    total_tickets int not null,
    available_tickets int not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null
);

create table if not exists users (
    id bigint auto_increment primary key,
    first_name varchar(255) not null,
    last_name varchar(255) not null,
    email varchar(255) not null unique,
    password varchar(255) not null,
    role varchar(255) not null,
    enabled boolean not null
);

create table if not exists bookings (
    id bigint auto_increment primary key,
    event_id bigint not null,
    user_id bigint not null,
    quantity int not null,
    total_price decimal(12,2) not null,
    status varchar(255) not null,
    booked_at datetime(6) not null,
    constraint fk_bookings_event foreign key (event_id) references events(id),
    constraint fk_bookings_user foreign key (user_id) references users(id)
);