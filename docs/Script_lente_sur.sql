CREATE DATABASE IF NOT EXISTS lentesur_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE lentesur_db;

DROP TABLE IF EXISTS luces;
DROP TABLE IF EXISTS camaras;
DROP TABLE IF EXISTS equipos;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(15) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(25) NOT NULL,
    CONSTRAINT uq_clientes_rut UNIQUE (rut),
    CONSTRAINT chk_clientes_rut_no_vacio CHECK (TRIM(rut) <> ''),
    CONSTRAINT chk_clientes_nombre_no_vacio CHECK (TRIM(nombre) <> ''),
    CONSTRAINT chk_clientes_correo_no_vacio CHECK (TRIM(correo) <> ''),
    CONSTRAINT chk_clientes_telefono_no_vacio CHECK (TRIM(telefono) <> '')
) ENGINE=InnoDB;

CREATE TABLE equipos (
    id_equipo INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(6) NOT NULL,
    marca VARCHAR(80) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    anio INT NOT NULL,
    precio_base DECIMAL(12, 2) NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'DISPONIBLE',
    tipo_equipo VARCHAR(10) NOT NULL,
    id_cliente INT NOT NULL,
    CONSTRAINT uq_equipos_codigo UNIQUE (codigo),
    CONSTRAINT chk_equipos_codigo_formato CHECK (codigo REGEXP '^[A-Z]{2}-[0-9]{3}$'),
    CONSTRAINT chk_equipos_marca_no_vacio CHECK (TRIM(marca) <> ''),
    CONSTRAINT chk_equipos_modelo_no_vacio CHECK (TRIM(modelo) <> ''),
    CONSTRAINT chk_equipos_anio_rango CHECK (anio BETWEEN 2015 AND 2026),
    CONSTRAINT chk_equipos_precio_base CHECK (precio_base > 0),
    CONSTRAINT chk_equipos_estado CHECK (estado IN ('DISPONIBLE', 'ARRENDADO', 'DEVUELTO')),
    CONSTRAINT chk_equipos_tipo CHECK (tipo_equipo IN ('CAMARA', 'LUZ')),
    CONSTRAINT fk_equipos_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes (id_cliente)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE camaras (
    id_equipo INT PRIMARY KEY,
    cantidad_lentes INT NOT NULL,
    tipo_camara VARCHAR(10) NOT NULL,
    CONSTRAINT chk_camaras_lentes CHECK (cantidad_lentes BETWEEN 1 AND 4),
    CONSTRAINT chk_camaras_tipo CHECK (tipo_camara IN ('FOTO', 'VIDEO')),
    CONSTRAINT fk_camaras_equipo FOREIGN KEY (id_equipo)
        REFERENCES equipos (id_equipo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE luces (
    id_equipo INT PRIMARY KEY,
    potencia_watts INT NOT NULL,
    tipo_luz VARCHAR(15) NOT NULL,
    CONSTRAINT chk_luces_potencia CHECK (potencia_watts BETWEEN 10 AND 1000),
    CONSTRAINT chk_luces_tipo CHECK (tipo_luz IN ('LED', 'HALOGENA')),
    CONSTRAINT fk_luces_equipo FOREIGN KEY (id_equipo)
        REFERENCES equipos (id_equipo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_equipos_cliente ON equipos (id_cliente);
CREATE INDEX idx_equipos_estado_tipo ON equipos (estado, tipo_equipo);

INSERT INTO clientes (rut, nombre, correo, telefono) VALUES
    ('16.482.910-4', 'Camila Soto', 'camila.soto@ejemplo.cl', '+56981234567'),
    ('18.234.567-9', 'Mateo Rojas', 'mateo.rojas@ejemplo.cl', '+56974561238');

INSERT INTO equipos (codigo, marca, modelo, anio, precio_base, estado, tipo_equipo, id_cliente) VALUES
    ('EQ-101', 'Sony', 'FX3', 2023, 45000.00, 'DISPONIBLE', 'CAMARA', 1),
    ('EQ-202', 'Aputure', '600d Pro', 2024, 30000.00, 'ARRENDADO', 'LUZ', 1),
    ('EQ-105', 'Canon', 'EOS R5', 2022, 40000.00, 'DEVUELTO', 'CAMARA', 2);

INSERT INTO camaras (id_equipo, cantidad_lentes, tipo_camara)
SELECT id_equipo, 2, 'VIDEO' FROM equipos WHERE codigo = 'EQ-101';

INSERT INTO luces (id_equipo, potencia_watts, tipo_luz)
SELECT id_equipo, 600, 'LED' FROM equipos WHERE codigo = 'EQ-202';

INSERT INTO camaras (id_equipo, cantidad_lentes, tipo_camara)
SELECT id_equipo, 1, 'FOTO' FROM equipos WHERE codigo = 'EQ-105';