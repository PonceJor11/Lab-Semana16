-- Script completo: las tres bases de datos (una por microservicio)

CREATE DATABASE IF NOT EXISTS cliente_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cliente_db;

CREATE TABLE IF NOT EXISTS clientes (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombres    VARCHAR(80)  NOT NULL,
    apellidos  VARCHAR(80)  NOT NULL,
    dni        VARCHAR(8)   NOT NULL UNIQUE,
    email      VARCHAR(100) NOT NULL,
    telefono   VARCHAR(9),
    direccion  VARCHAR(150)
) ENGINE=InnoDB;

INSERT INTO clientes (nombres, apellidos, dni, email, telefono, direccion) VALUES
('María Fernanda', 'Quispe Torres', '70123456', 'maria.quispe@correo.com', '987654321', 'Av. Los Ficus 123, Santa Anita'),
('Carlos Alberto', 'Rojas Mendoza', '45678912', 'carlos.rojas@correo.com', '912345678', 'Jr. Las Flores 456, Ate'),
('Lucía Elena', 'Paredes Castro', '72345678', 'lucia.paredes@correo.com', '965432187', 'Calle Los Pinos 789, La Molina');

CREATE DATABASE IF NOT EXISTS servicio_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE servicio_db;

CREATE TABLE IF NOT EXISTS servicios (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(80)   NOT NULL UNIQUE,
    descripcion     VARCHAR(200),
    tipo            VARCHAR(20)   NOT NULL,
    tarifa_mensual  DECIMAL(10,2) NOT NULL,
    activo          BIT(1)        NOT NULL DEFAULT 1
) ENGINE=InnoDB;

INSERT INTO servicios (nombre, descripcion, tipo, tarifa_mensual, activo) VALUES
('Agua Potable', 'Suministro de agua potable y alcantarillado', 'AGUA', 45.50, 1),
('Energía Eléctrica', 'Suministro de energía eléctrica domiciliaria', 'LUZ', 89.90, 1),
('Internet Fibra 200 Mbps', 'Plan de internet por fibra óptica', 'INTERNET', 79.00, 1);

CREATE DATABASE IF NOT EXISTS recibo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE recibo_db;

-- cliente_id y servicio_id son referencias lógicas: viven en otras bases de datos (otros microservicios).
CREATE TABLE IF NOT EXISTS recibos (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id         BIGINT        NOT NULL,
    servicio_id        BIGINT        NOT NULL,
    periodo            VARCHAR(7)    NOT NULL,
    monto              DECIMAL(10,2) NOT NULL,
    fecha_emision      DATE          NOT NULL,
    fecha_vencimiento  DATE          NOT NULL,
    fecha_pago         DATE,
    estado             VARCHAR(20)   NOT NULL
) ENGINE=InnoDB;

INSERT INTO recibos (cliente_id, servicio_id, periodo, monto, fecha_emision, fecha_vencimiento, fecha_pago, estado) VALUES
(1, 1, '2026-11', 45.50, '2026-11-01', '2026-11-15', '2026-11-10', 'PAGADO'),
(1, 2, '2026-12', 89.90, '2026-12-01', '2026-12-15', NULL, 'PENDIENTE'),
(2, 3, '2026-12', 79.00, '2026-12-01', '2026-12-15', NULL, 'PENDIENTE');
