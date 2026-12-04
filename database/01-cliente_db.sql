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
