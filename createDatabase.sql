create or replace table certificate
(
    uuid      uuid        not null
        primary key,
    nameShort varchar(8)  not null,
    name      varchar(50) not null
);

create or replace table format
(
    uuid uuid        not null
        primary key,
    name varchar(30) not null
);

create or replace table user
(
    uuid         uuid         not null
        primary key,
    hash         varchar(255) not null,
    role         varchar(15)  null,
    title        varchar(20)  null,
    firstName    varchar(30)  not null,
    lastName     varchar(30)  not null,
    emailAddress varchar(50)  not null,
    phoneNumber  varchar(50)  null,
    affiliation  varchar(20)  not null,
    company      varchar(50)  null
);

create or replace table participant
(
    uuid            uuid        not null,
    professionType  varchar(50) not null,
    universityShort varchar(10) not null,
    facultyShort    varchar(10) not null,
    department      varchar(50) not null,
    postAddress     varchar(50) not null,
    constraint participant_user_uuid_fk
        foreign key (uuid) references user (uuid)
);

create or replace table trainer
(
    uuid uuid not null,
    constraint trainer_user_uuid_fk
        foreign key (uuid) references user (uuid)
);

create or replace table workshop
(
    uuid            uuid         not null
        primary key,
    name            varchar(200) not null,
    description     varchar(500) not null,
    format          uuid         not null,
    trainer         uuid         not null,
    workload        int          not null,
    participantsMin int          not null,
    participantsMax int          not null,
    certificate     uuid         null,
    constraint workshop_certificate_uuid_fk
        foreign key (certificate) references certificate (uuid),
    constraint workshop_format_uuid_fk
        foreign key (format) references format (uuid),
    constraint workshop_trainer_uuid_fk
        foreign key (trainer) references trainer (uuid)
);

create or replace table timeslot
(
    uuid      uuid        not null
        primary key,
    workshop  uuid        not null,
    timeStart datetime    not null,
    timeEnd   datetime    not null,
    room      varchar(10) not null,
    constraint timeSlot_workshop_uuid_fk
        foreign key (workshop) references workshop (uuid)
);

create or replace table workshopparticipant
(
    uuidWorkshop    uuid         not null,
    uuidParticipant uuid         not null,
    status          varchar(15)  null,
    memo            varchar(250) null,
    constraint workshopParticipant_participant_uuid_fk
        foreign key (uuidParticipant) references participant (uuid),
    constraint workshopParticipant_workshop_uuid_fk
        foreign key (uuidWorkshop) references workshop (uuid)
);


