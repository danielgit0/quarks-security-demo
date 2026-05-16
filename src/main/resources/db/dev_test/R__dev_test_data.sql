-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends on the database
-- insert into myentity (id, field) values(1, 'field-1');
-- insert into myentity (id, field) values(2, 'field-2');
-- insert into myentity (id, field) values(3, 'field-3');
-- alter sequence myentity_seq restart with 4;

-- pg_dump --host localhost --port 5432 --username demo --format plain --verbose --file /tmp/profile_picture.sql --table profile_picture --data-only --column-inserts

insert into profiles (id, first_name, last_name, number, type, created_at, updated_at)
values
    ('46329181-f7f8-4639-b203-7c1a9d3a110b', 'Charles Montgomery Plantagenet Schicklgruber', 'Burns',
     '12345678', 'EMPLOYER',now(), NULL),

    ('0b8a56d5-b07e-4b07-9f38-586af30dbfc8', 'Gary', 'Chalmers',
     '87654321', 'EMPLOYER', now(), NULL),

    ('fbc51a14-08ef-4b3c-9b56-9e77f60ad37b', 'Carl', 'Carlson',
     '11111111', 'EMPLOYEE', now(), NULL),

    ('e1e09534-b43c-45b4-b09d-5b89e7c8239f', 'Edna', 'Krabappel',
     '11111111', 'EMPLOYEE',now(), NULL),

    ('b3d7d3d9-69d1-4011-8c2a-22f23b4b7b9d', 'Homero', 'Simpson',
     '33333333', 'EMPLOYEE',now(), NULL),

    ('77d3d749-29fd-46f2-b0f6-8a71e792a27e', 'Elizabeth', 'Hoover',
     '44444444', 'EMPLOYEE',now(), NULL),

    ('481f9d15-c324-45c2-bc7f-f2b453cb2e04', 'Lenny', 'Leonard',
     '55555555','EMPLOYEE', now(), NULL),

    ('68a2df6e-f2ad-4f7c-b302-8ee7c132e6f1', 'Seymour', 'Skinner',
     '66666666', 'EMPLOYEE',now(), NULL),

    ('7a5df8a1-8681-422d-9161-1cf6b17586a2', 'Waylon', 'Smithers',
     '77777777', 'EMPLOYEE',now(), NULL),

    ('c5eb52f1-650f-4bb1-9d55-b65b4c891c7a', 'Willie', 'MacDougal',
     '88888888', 'EMPLOYEE',now(), NULL);

insert into companies (id, name, profile_id, address, created_at, updated_at)
values
    ('44444444-f7f8-4639-b203-7c1a9d3a110b', 'Springfield Nuclear Power Plant', '46329181-f7f8-4639-b203-7c1a9d3a110b', 'dirección a la tica...', now(), NULL),
    ('11111111-f7f8-4639-b203-7c1a9d3a110b', 'Eye Caramba', '0b8a56d5-b07e-4b07-9f38-586af30dbfc8', 'del palo de jocote contiguo a la antigua estación de trenes, 25m E y 5cm S', now(), NULL);
