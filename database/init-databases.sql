-- Usado por docker-compose para crear las 3 bases vacías (Hibernate crea las tablas).
CREATE DATABASE IF NOT EXISTS cliente_db  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS servicio_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS recibo_db   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
