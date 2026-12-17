create database if not exists autofix;
use autofix;

create table if not exists tipo_vehiculo (
    id_tipo int auto_increment primary key,
    nombre varchar(30) not null unique
);

create table if not exists vehiculo (
    id_vehiculo int auto_increment primary key,
    id_tipo int not null,
    patente varchar(10) not null unique,
    marca varchar(60) not null,
    modelo varchar(60) not null,
    detalle varchar(30) not null,
    foreign key (id_tipo) references tipo_vehiculo(id_tipo)
);

create table if not exists orden_trabajo (
    id_orden int auto_increment primary key,
    id_vehiculo int not null,
    mecanico varchar(100) not null,
    descripcion varchar(255) not null,
    descuento double not null default 0.0,
    total_final double not null,
    foreign key (id_vehiculo) references vehiculo(id_vehiculo) on delete cascade
);

insert ignore into tipo_vehiculo (id_tipo, nombre) values (1, 'Auto'), (2, 'Camioneta');