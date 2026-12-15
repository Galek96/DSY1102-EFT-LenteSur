CREATE DATABASE IF NOT EXISTS lentesur_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE lentesur_db;

CREATE TABLE IF NOT EXISTS clientes (
                                        id_cliente INT AUTO_INCREMENT PRIMARY KEY,
                                        rut VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(30) NOT NULL
    );

CREATE TABLE IF NOT EXISTS equipos (
                                       id_equipo INT AUTO_INCREMENT PRIMARY KEY,
                                       codigo VARCHAR(40) NOT NULL UNIQUE,
    marca VARCHAR(80) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    anio INT NOT NULL,
    precio_base DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    tipo_equipo VARCHAR(20) NOT NULL,
    id_cliente INT NOT NULL,
    CONSTRAINT fk_equipos_clientes
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
    );

CREATE TABLE IF NOT EXISTS camaras (
                                       id_equipo INT PRIMARY KEY,
                                       cantidad_lentes INT NOT NULL,
                                       tipo_camara VARCHAR(60) NOT NULL,
    CONSTRAINT fk_camaras_equipos
    FOREIGN KEY (id_equipo) REFERENCES equipos(id_equipo)
    ON UPDATE CASCADE
    ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS luces (
                                     id_equipo INT PRIMARY KEY,
                                     potencia_watts INT NOT NULL,
                                     temperatura_color_k INT NOT NULL,
                                     CONSTRAINT fk_luces_equipos
                                     FOREIGN KEY (id_equipo) REFERENCES equipos(id_equipo)
    ON UPDATE CASCADE
    ON DELETE CASCADE
    );

INSERT IGNORE INTO clientes (id_cliente, rut, nombre, correo, telefono) VALUES
(1, '16.482.910-4', 'Camila Soto', 'camila.soto@ejemplo.cl', '+56981234567'),
(2, '18.234.567-9', 'Mateo Rojas', 'mateo.rojas@ejemplo.cl', '+56974561238');

INSERT IGNORE INTO equipos (id_equipo, codigo, marca, modelo, anio, precio_base, estado, tipo_equipo, id_cliente) VALUES
(1, 'EQ-101', 'Sony', 'FX3', 2023, 45000.00, 'DISPONIBLE', 'CAMARA', 1),
(3, 'EQ-105', 'Canon', 'EOS R5', 2022, 40000.00, 'DEVUELTO', 'CAMARA', 2);

INSERT IGNORE INTO camaras (id_equipo, cantidad_lentes, tipo_camara) VALUES
(1, 2, 'VIDEO'),
(3, 1, 'FOTO');