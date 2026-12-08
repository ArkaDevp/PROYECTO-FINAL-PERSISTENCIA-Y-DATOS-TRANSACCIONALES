-- 1. Crear el esquema de Recursos Humanos
CREATE DATABASE IF NOT EXISTS recursos_humanos 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. Crear el usuario Poli01 
CREATE USER IF NOT EXISTS 'Poli01'@'localhost' IDENTIFIED BY 'Poli1234';

-- 3. Asignar permisos sobre la base de datos recursos_humanos
GRANT ALL PRIVILEGES ON recursos_humanos.* TO 'Poli01'@'localhost';

-- 4. Aplicar cambios de privilegios
FLUSH PRIVILEGES;