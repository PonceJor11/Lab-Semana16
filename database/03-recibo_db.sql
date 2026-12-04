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
