CREATE DATABASE IF NOT EXISTS cotizaciones_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cotizaciones_db;

-- 1) Empleados de la empresa (sin roles de admin/usuario)
CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(50) NOT NULL DEFAULT 'empresa',
    correo VARCHAR(150) NOT NULL UNIQUE,
    clave VARCHAR(255) NOT NULL,
    nombre_usuario VARCHAR(150) NOT NULL,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO usuarios (tenant_id, correo, clave, nombre_usuario) VALUES
('empresa', 'empleado1@empresa.cl', '123456', 'Empleado Uno'),
('empresa', 'empleado2@empresa.cl', '123456', 'Empleado Dos')
ON DUPLICATE KEY UPDATE nombre_usuario = VALUES(nombre_usuario);

-- 2) Registro de inicios de sesión (para ver cada login en la BD)
CREATE TABLE IF NOT EXISTS historial_logins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NULL,
    correo VARCHAR(150) NOT NULL,
    nombre_usuario VARCHAR(150) NOT NULL,
    fecha_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL
);

-- 3) Productos / ítems de cotización (con 3 iniciales + los que ingreses)
CREATE TABLE IF NOT EXISTS cotizacion_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    descripcion VARCHAR(255) NOT NULL,
    precio DOUBLE NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    NombreCliente VARCHAR(150) NOT NULL,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO cotizacion_items (descripcion, precio, cantidad, NombreCliente) VALUES
('Teclado Mecánico RGB', 35990, 1, 'Cliente Inicial'),
('Mouse Inalámbrico', 14990, 2, 'Cliente Inicial'),
('Audífonos Gamer', 24990, 1, 'Cliente Inicial');