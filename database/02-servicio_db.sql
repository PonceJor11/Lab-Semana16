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
