CREATE DATABASE IF NOT EXISTS gym_et
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE gym_et;

CREATE TABLE IF NOT EXISTS socios (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS membresias (
    id_membresia INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL unique,
    tipo_membresia VARCHAR(20) NOT NULL,
    precio_base DOUBLE NOT NULL,
    duracion_meses INT NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    costo_matricula DOUBLE DEFAULT 0,
    incluye_entrenador BOOLEAN DEFAULT FALSE,
    id_socio INT NOT NULL,
    CONSTRAINT fk_membresia_socio
		FOREIGN KEY (id_socio)
        REFERENCES socios(id_socio)
);

INSERT IGNORE INTO socios (id_socio, rut, nombre, telefono) VALUES
/*(1, '19.456.789-0', 'Camila Soto', '+56987654321'),
(2, '20.123.456-7', 'Matías Rojas', '+56976543210'),
(3, '18.987.654-3', 'Valentina Muñoz', '+56965432109'),
(4, '21.345.678-9', 'Diego Contreras', '+56954321098'),*/
(5, '21.166.850-4', 'Ignacio Quijada', '+56965967196');

INSERT IGNORE INTO membresias (id_membresia, codigo, tipo_membresia, precio_base, duracion_meses, activa, costo_matricula, incluye_entrenador, id_socio) VALUES
(1, 'MEM-001', 'BASICA', 25000, 1, TRUE, 10000, FALSE, 1),
(2, 'MEM-002', 'PREMIUM', 40000, 6, TRUE, 0, TRUE, 2);

SELECT * FROM socios;

SELECT m.id_membresia,
       m.codigo,
       m.tipo_membresia,
       m.precio_base,
       m.duracion_meses,
       m.activa,
       s.nombre AS socio,
       s.rut
FROM membresias m
INNER JOIN socios s
    ON m.id_socio = s.id_socio;

ALTER TABLE membresias ADD CONSTRAINT uk_membresia_socio UNIQUE (id_socio);
USE gym_et;

ALTER TABLE socios ADD CONSTRAINT uk_socios_rut UNIQUE (rut);
ALTER TABLE membresias ADD CONSTRAINT uk_membresias_codigo UNIQUE (codigo);
ALTER TABLE membresias ADD CONSTRAINT uk_membresias_socio UNIQUE (id_socio);