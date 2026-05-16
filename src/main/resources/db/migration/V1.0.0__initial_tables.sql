create table profiles
(
    id         uuid                        not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone,
    first_name varchar(255)                not null,
    last_name  varchar(255)                not null,
    number     varchar(255)                not null,
    type       varchar(255) check (type in ('EMPLOYER', 'EMPLOYEE')),
    primary key (id)
);

create table companies
(
    id         uuid                        not null,
    profile_id uuid                        not null,
    created_at timestamp(6) with time zone not null,
    updated_at timestamp(6) with time zone,
    address    varchar(255),
    name       varchar(255)                not null,
    primary key (id),

    constraint fk_companies_profile
        foreign key (profile_id)
            references profiles (id)
            on delete cascade
);
